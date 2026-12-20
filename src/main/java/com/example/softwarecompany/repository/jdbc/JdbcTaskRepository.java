package com.example.softwarecompany.repository.jdbc;

import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.TaskStatus;
import com.example.softwarecompany.repository.TaskRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcTaskRepository extends AbstractJdbcRepository<Task> implements TaskRepository {
    private static final String ACTIVE = "('TODO', 'IN_PROGRESS')";

    private static final String SELECT = "SELECT t.*, " + RowMappers.PROJECT_COLUMNS + ", "
            + RowMappers.CLIENT_COLUMNS + ", " + RowMappers.DEVELOPER_COLUMNS + """
             FROM task t
            JOIN project p ON p.id = t.project_id
            JOIN client c ON c.id = p.client_id
            LEFT JOIN developer d ON d.id = t.developer_id
            """;

    private static final String ORDER = " ORDER BY CASE t.status WHEN 'IN_PROGRESS' THEN 0 WHEN 'TODO' THEN 1 "
            + "WHEN 'DONE' THEN 2 ELSE 3 END, t.created_at DESC, t.id DESC";

    private static final RowMapper<Task> ROW_MAPPER = (rs, rowNum) -> {
        Project project = RowMappers.project(rs, "p_", RowMappers.client(rs, "c_"));
        rs.getLong("d_id");
        Developer developer = rs.wasNull() ? null : RowMappers.developer(rs, "d_");
        Task task = new Task(rs.getLong("id"), project, developer, rs.getString("title"),
                rs.getString("description"), rs.getInt("estimated_hours"), rs.getBigDecimal("cost"));
        task.setStatus(TaskStatus.valueOf(rs.getString("status")));
        task.setCreatedAt(RowMappers.toDateTime(rs.getTimestamp("created_at")));
        task.setCompletedAt(RowMappers.toDateTime(rs.getTimestamp("completed_at")));
        return task;
    };

    public JdbcTaskRepository(JdbcTemplate jdbc) {
        super(jdbc, "task");
    }

    @Override
    protected RowMapper<Task> rowMapper() {
        return ROW_MAPPER;
    }

    @Override
    public List<Task> findAll() {
        return queryList(SELECT + ORDER);
    }

    @Override
    public Optional<Task> findById(Long id) {
        return queryOne(SELECT + "WHERE t.id = ?", id);
    }

    @Override
    public List<Task> findByProjectId(Long projectId) {
        return queryList(SELECT + "WHERE t.project_id = ?" + ORDER, projectId);
    }

    @Override
    public List<Task> findByDeveloperId(Long developerId) {
        return queryList(SELECT + "WHERE t.developer_id = ?" + ORDER, developerId);
    }

    @Override
    public List<Task> findByStatus(TaskStatus status) {
        return queryList(SELECT + "WHERE t.status = ?" + ORDER, status.name());
    }

    @Override
    public int countActiveByDeveloperId(Long developerId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM task WHERE developer_id = ? AND status IN " + ACTIVE,
                Integer.class, developerId);
        return count == null ? 0 : count;
    }

    @Override
    public int countActiveByDeveloperAndProject(Long developerId, Long projectId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM task WHERE developer_id = ? AND project_id = ? AND status IN " + ACTIVE,
                Integer.class, developerId, projectId);
        return count == null ? 0 : count;
    }

    @Override
    public Map<Long, Integer> countActiveGroupedByDeveloper() {
        Map<Long, Integer> result = new HashMap<>();
        jdbc.query("SELECT developer_id, COUNT(*) AS cnt FROM task WHERE developer_id IS NOT NULL "
                + "AND status IN " + ACTIVE + " GROUP BY developer_id", rs -> {
            result.put(rs.getLong("developer_id"), rs.getInt("cnt"));
        });
        return result;
    }

    @Override
    public Map<TaskStatus, Long> countByStatus() {
        Map<TaskStatus, Long> result = new EnumMap<>(TaskStatus.class);
        for (TaskStatus s : TaskStatus.values()) {
            result.put(s, 0L);
        }
        jdbc.query("SELECT status, COUNT(*) AS cnt FROM task GROUP BY status", rs -> {
            result.put(TaskStatus.valueOf(rs.getString("status")), rs.getLong("cnt"));
        });
        return result;
    }

    @Override
    public Task save(Task task) {
        Long developerId = task.getDeveloper() == null ? null : task.getDeveloper().getId();
        if (task.getId() == null) {
            long id = insert("""
                    INSERT INTO task (project_id, developer_id, title, description, estimated_hours, cost, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?)""",
                    task.getProjectId(), developerId, task.getTitle(), task.getDescription(),
                    task.getEstimatedHours(), task.getCost(), task.getStatus().name());
            task.setId(id);
            task.setCreatedAt(LocalDateTime.now());
        } else {
            jdbc.update("UPDATE task SET status = ?, completed_at = ? WHERE id = ?",
                    task.getStatus().name(), RowMappers.toTimestamp(task.getCompletedAt()), task.getId());
        }
        return task;
    }
}
