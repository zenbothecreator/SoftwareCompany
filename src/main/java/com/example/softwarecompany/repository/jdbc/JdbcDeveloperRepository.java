package com.example.softwarecompany.repository.jdbc;

import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.repository.DeveloperRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcDeveloperRepository extends AbstractJdbcRepository<Developer> implements DeveloperRepository {
    private static final RowMapper<Developer> ROW_MAPPER = (rs, rowNum) -> RowMappers.developer(rs, "");

    public JdbcDeveloperRepository(JdbcTemplate jdbc) {
        super(jdbc, "developer");
    }

    @Override
    protected RowMapper<Developer> rowMapper() {
        return ROW_MAPPER;
    }

    @Override
    public List<Developer> findAll() {
        return queryList("SELECT * FROM developer ORDER BY name");
    }

    @Override
    public Optional<Developer> findById(Long id) {
        return queryOne("SELECT * FROM developer WHERE id = ?", id);
    }

    @Override
    public Optional<Developer> findByEmail(String email) {
        return queryOne("SELECT * FROM developer WHERE LOWER(email) = LOWER(?)", email);
    }

    @Override
    public List<Developer> findBySpecialization(Specialization specialization) {
        return queryList("SELECT * FROM developer WHERE specialization = ? ORDER BY rating DESC, name",
                specialization.name());
    }

    @Override
    public List<Developer> findByProjectId(Long projectId) {
        return queryList("""
                SELECT d.* FROM developer d
                JOIN project_developer pd ON pd.developer_id = d.id
                WHERE pd.project_id = ?
                ORDER BY pd.joined_at, d.name""", projectId);
    }

    @Override
    public Developer save(Developer developer) {
        if (developer.getId() == null) {
            long id = insert("""
                    INSERT INTO developer (name, email, specialization, experience, rating, hourly_rate, skills)
                    VALUES (?, ?, ?, ?, ?, ?, ?)""",
                    developer.getName(), developer.getEmail(), developer.getSpecialization().name(),
                    developer.getExperience(), developer.getRating(), developer.getHourlyRate(),
                    developer.getSkills());
            developer.setId(id);
            developer.setCreatedAt(LocalDateTime.now());
        } else {
            jdbc.update("""
                    UPDATE developer SET name = ?, email = ?, specialization = ?, experience = ?,
                           rating = ?, hourly_rate = ?, skills = ?
                    WHERE id = ?""",
                    developer.getName(), developer.getEmail(), developer.getSpecialization().name(),
                    developer.getExperience(), developer.getRating(), developer.getHourlyRate(),
                    developer.getSkills(), developer.getId());
        }
        return developer;
    }

    @Override
    public Map<Specialization, Long> countBySpecialization() {
        Map<Specialization, Long> result = new EnumMap<>(Specialization.class);
        for (Specialization s : Specialization.values()) {
            result.put(s, 0L);
        }
        jdbc.query("SELECT specialization, COUNT(*) AS cnt FROM developer GROUP BY specialization",
                rs -> {
                    result.put(Specialization.valueOf(rs.getString("specialization")), rs.getLong("cnt"));
                });
        return result;
    }
}
