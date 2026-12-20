package com.example.softwarecompany.repository.jdbc;

import com.example.softwarecompany.model.Client;
import com.example.softwarecompany.repository.ClientRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcClientRepository extends AbstractJdbcRepository<Client> implements ClientRepository {
    private static final RowMapper<Client> ROW_MAPPER = (rs, rowNum) -> RowMappers.client(rs, "");

    public JdbcClientRepository(JdbcTemplate jdbc) {
        super(jdbc, "client");
    }

    @Override
    protected RowMapper<Client> rowMapper() {
        return ROW_MAPPER;
    }

    @Override
    public List<Client> findAll() {
        return queryList("SELECT * FROM client ORDER BY name");
    }

    @Override
    public Optional<Client> findById(Long id) {
        return queryOne("SELECT * FROM client WHERE id = ?", id);
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        return queryOne("SELECT * FROM client WHERE LOWER(email) = LOWER(?)", email);
    }

    @Override
    public Client save(Client client) {
        if (client.getId() == null) {
            long id = insert("""
                    INSERT INTO client (name, email, company, phone, password_hash)
                    VALUES (?, ?, ?, ?, ?)""",
                    client.getName(), client.getEmail(), client.getCompany(), client.getPhone(),
                    client.getPasswordHash());
            client.setId(id);
            client.setCreatedAt(LocalDateTime.now());
        } else {
            jdbc.update("""
                    UPDATE client SET name = ?, email = ?, company = ?, phone = ?, password_hash = ?
                    WHERE id = ?""",
                    client.getName(), client.getEmail(), client.getCompany(), client.getPhone(),
                    client.getPasswordHash(), client.getId());
        }
        return client;
    }
}
