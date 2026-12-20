package com.example.softwarecompany.repository.jdbc;

import com.example.softwarecompany.model.Priority;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.model.Ticket;
import com.example.softwarecompany.model.TicketStatus;
import com.example.softwarecompany.repository.TicketRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcTicketRepository extends AbstractJdbcRepository<Ticket> implements TicketRepository {
    private static final String SELECT = "SELECT tk.*, " + RowMappers.PROJECT_COLUMNS + ", "
            + RowMappers.CLIENT_COLUMNS + """
             FROM ticket tk
            JOIN project p ON p.id = tk.project_id
            JOIN client c ON c.id = p.client_id
            """;

    private static final String ORDER = " ORDER BY tk.created_at DESC, tk.id DESC";

    private static final RowMapper<Ticket> ROW_MAPPER = (rs, rowNum) -> {
        Project project = RowMappers.project(rs, "p_", RowMappers.client(rs, "c_"));
        Ticket ticket = new Ticket(rs.getLong("id"), project, rs.getString("title"), rs.getString("description"),
                Specialization.valueOf(rs.getString("specialization")),
                Priority.valueOf(rs.getString("priority")));
        ticket.setStatus(TicketStatus.valueOf(rs.getString("status")));
        long taskId = rs.getLong("task_id");
        ticket.setTaskId(rs.wasNull() ? null : taskId);
        ticket.setCreatedAt(RowMappers.toDateTime(rs.getTimestamp("created_at")));
        return ticket;
    };

    public JdbcTicketRepository(JdbcTemplate jdbc) {
        super(jdbc, "ticket");
    }

    @Override
    protected RowMapper<Ticket> rowMapper() {
        return ROW_MAPPER;
    }

    @Override
    public List<Ticket> findAll() {
        return queryList(SELECT + ORDER);
    }

    @Override
    public Optional<Ticket> findById(Long id) {
        return queryOne(SELECT + "WHERE tk.id = ?", id);
    }

    @Override
    public List<Ticket> findByStatus(TicketStatus status) {
        return queryList(SELECT + "WHERE tk.status = ?" + ORDER, status.name());
    }

    @Override
    public List<Ticket> findByClientId(Long clientId) {
        return queryList(SELECT + "WHERE c.id = ?" + ORDER, clientId);
    }

    @Override
    public List<Ticket> findByProjectId(Long projectId) {
        return queryList(SELECT + "WHERE tk.project_id = ?" + ORDER, projectId);
    }

    @Override
    public long countByStatus(TicketStatus status) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM ticket WHERE status = ?", Long.class, status.name());
        return count == null ? 0 : count;
    }

    @Override
    public Ticket save(Ticket ticket) {
        if (ticket.getId() == null) {
            long id = insert("""
                    INSERT INTO ticket (project_id, title, description, specialization, priority, status, task_id)
                    VALUES (?, ?, ?, ?, ?, ?, ?)""",
                    ticket.getProjectId(), ticket.getTitle(), ticket.getDescription(),
                    ticket.getSpecialization().name(), ticket.getPriority().name(),
                    ticket.getStatus().name(), ticket.getTaskId());
            ticket.setId(id);
            ticket.setCreatedAt(LocalDateTime.now());
        } else {
            jdbc.update("UPDATE ticket SET status = ?, task_id = ? WHERE id = ?",
                    ticket.getStatus().name(), ticket.getTaskId(), ticket.getId());
        }
        return ticket;
    }
}
