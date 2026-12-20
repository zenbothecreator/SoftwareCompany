package com.example.softwarecompany.repository.jdbc;

import com.example.softwarecompany.model.Client;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Specialization;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

final class RowMappers {
    static final String CLIENT_COLUMNS = """
            c.id AS c_id, c.name AS c_name, c.email AS c_email, c.company AS c_company,
            c.phone AS c_phone, c.password_hash AS c_password_hash, c.created_at AS c_created_at""";

    static final String PROJECT_COLUMNS = """
            p.id AS p_id, p.name AS p_name, p.description AS p_description, p.budget AS p_budget,
            p.status AS p_status, p.deadline AS p_deadline, p.created_at AS p_created_at""";

    static final String DEVELOPER_COLUMNS = """
            d.id AS d_id, d.name AS d_name, d.email AS d_email, d.specialization AS d_specialization,
            d.experience AS d_experience, d.rating AS d_rating, d.hourly_rate AS d_hourly_rate,
            d.skills AS d_skills, d.created_at AS d_created_at""";

    private RowMappers() {
    }

    static Developer developer(ResultSet rs, String prefix) throws SQLException {
        Developer developer = new Developer(
                rs.getLong(prefix + "id"),
                rs.getString(prefix + "name"),
                rs.getString(prefix + "email"),
                Specialization.valueOf(rs.getString(prefix + "specialization")),
                rs.getInt(prefix + "experience"),
                rs.getDouble(prefix + "rating"),
                rs.getBigDecimal(prefix + "hourly_rate"),
                rs.getString(prefix + "skills"));
        developer.setCreatedAt(toDateTime(rs.getTimestamp(prefix + "created_at")));
        return developer;
    }

    static Client client(ResultSet rs, String prefix) throws SQLException {
        Client client = new Client(
                rs.getLong(prefix + "id"),
                rs.getString(prefix + "name"),
                rs.getString(prefix + "email"),
                rs.getString(prefix + "company"),
                rs.getString(prefix + "phone"));
        client.setPasswordHash(rs.getString(prefix + "password_hash"));
        client.setCreatedAt(toDateTime(rs.getTimestamp(prefix + "created_at")));
        return client;
    }

    static Project project(ResultSet rs, String prefix, Client client) throws SQLException {
        Date deadline = rs.getDate(prefix + "deadline");
        Project project = new Project(
                rs.getLong(prefix + "id"),
                rs.getString(prefix + "name"),
                rs.getString(prefix + "description"),
                client,
                rs.getBigDecimal(prefix + "budget"),
                deadline == null ? null : deadline.toLocalDate());
        project.setStatus(ProjectStatus.valueOf(rs.getString(prefix + "status")));
        project.setCreatedAt(toDateTime(rs.getTimestamp(prefix + "created_at")));
        return project;
    }

    static LocalDateTime toDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    static Timestamp toTimestamp(LocalDateTime dateTime) {
        return dateTime == null ? null : Timestamp.valueOf(dateTime);
    }
}
