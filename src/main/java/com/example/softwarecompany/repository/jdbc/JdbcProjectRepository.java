package com.example.softwarecompany.repository.jdbc;

import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.repository.ProjectRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcProjectRepository extends AbstractJdbcRepository<Project> implements ProjectRepository {
    private static final String SELECT = "SELECT " + RowMappers.PROJECT_COLUMNS + ", " + RowMappers.CLIENT_COLUMNS
            + " FROM project p JOIN client c ON c.id = p.client_id ";

    private static final RowMapper<Project> ROW_MAPPER =
            (rs, rowNum) -> RowMappers.project(rs, "p_", RowMappers.client(rs, "c_"));

    public JdbcProjectRepository(JdbcTemplate jdbc) {
        super(jdbc, "project");
    }

    @Override
    protected RowMapper<Project> rowMapper() {
        return ROW_MAPPER;
    }

    @Override
    public List<Project> findAll() {
        return queryList(SELECT + "ORDER BY p.created_at DESC, p.id DESC");
    }

    @Override
    public Optional<Project> findById(Long id) {
        return queryOne(SELECT + "WHERE p.id = ?", id);
    }

    @Override
    public List<Project> findByClientId(Long clientId) {
        return queryList(SELECT + "WHERE p.client_id = ? ORDER BY p.created_at DESC, p.id DESC", clientId);
    }

    @Override
    public List<Project> findByStatus(ProjectStatus status) {
        return queryList(SELECT + "WHERE p.status = ? ORDER BY p.created_at DESC, p.id DESC", status.name());
    }

    @Override
    public List<Project> findByDeveloperId(Long developerId) {
        return queryList(SELECT + """
                JOIN project_developer pd ON pd.project_id = p.id
                WHERE pd.developer_id = ? ORDER BY p.created_at DESC""", developerId);
    }

    @Override
    public Project save(Project project) {
        Date deadline = project.getDeadline() == null ? null : Date.valueOf(project.getDeadline());
        if (project.getId() == null) {
            long id = insert("""
                    INSERT INTO project (client_id, name, description, budget, status, deadline)
                    VALUES (?, ?, ?, ?, ?, ?)""",
                    project.getClient().getId(), project.getName(), project.getDescription(),
                    project.getBudget(), project.getStatus().name(), deadline);
            project.setId(id);
            project.setCreatedAt(LocalDateTime.now());
        } else {
            jdbc.update("""
                    UPDATE project SET name = ?, description = ?, budget = ?, status = ?, deadline = ?
                    WHERE id = ?""",
                    project.getName(), project.getDescription(), project.getBudget(),
                    project.getStatus().name(), deadline, project.getId());
        }
        return project;
    }

    @Override
    public void addMember(Long projectId, Long developerId) {
        jdbc.update("INSERT INTO project_developer (project_id, developer_id) VALUES (?, ?)",
                projectId, developerId);
    }

    @Override
    public void removeMember(Long projectId, Long developerId) {
        jdbc.update("DELETE FROM project_developer WHERE project_id = ? AND developer_id = ?",
                projectId, developerId);
    }

    @Override
    public Map<ProjectStatus, Long> countByStatus() {
        Map<ProjectStatus, Long> result = new EnumMap<>(ProjectStatus.class);
        for (ProjectStatus s : ProjectStatus.values()) {
            result.put(s, 0L);
        }
        jdbc.query("SELECT status, COUNT(*) AS cnt FROM project GROUP BY status", rs -> {
            result.put(ProjectStatus.valueOf(rs.getString("status")), rs.getLong("cnt"));
        });
        return result;
    }
}
