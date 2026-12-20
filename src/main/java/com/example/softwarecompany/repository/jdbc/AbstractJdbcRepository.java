package com.example.softwarecompany.repository.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Optional;

abstract class AbstractJdbcRepository<T> {
    protected final JdbcTemplate jdbc;
    private final String table;

    protected AbstractJdbcRepository(JdbcTemplate jdbc, String table) {
        this.jdbc = jdbc;
        this.table = table;
    }

    protected abstract RowMapper<T> rowMapper();

    protected List<T> queryList(String sql, Object... args) {
        return jdbc.query(sql, rowMapper(), args);
    }

    protected Optional<T> queryOne(String sql, Object... args) {
        List<T> rows = jdbc.query(sql, rowMapper(), args);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.getFirst());
    }

    protected long insert(String sql, Object... args) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            return ps;
        }, keyHolder);
        Map<String, Object> keys = keyHolder.getKeys();
        if (keys == null || keys.isEmpty()) {
            throw new IllegalStateException("No key generated for " + table);
        }
        Object id = keys.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase("id"))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(keys.values().iterator().next());
        return ((Number) id).longValue();
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM " + table + " WHERE id = ?", id);
    }

    public boolean existsById(Long id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    public long count() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return count == null ? 0 : count;
    }
}
