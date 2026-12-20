package com.example.softwarecompany.model;

import com.example.softwarecompany.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.regex.Pattern;

public abstract class Person {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Long id;
    private String name;
    private String email;
    private LocalDateTime createdAt;

    protected Person(Long id, String name, String email) {
        this.id = id;
        setName(name);
        setEmail(email);
    }

    public abstract String getRole();

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name must not be empty");
        }
        if (name.length() > 100) {
            throw new ValidationException("Name must be at most 100 characters");
        }
        this.name = name.trim();
    }

    public String getEmail() { return email; }

    public final void setEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Invalid e-mail: " + email);
        }
        this.email = email.trim().toLowerCase();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getInitials() {
        StringBuilder initials = new StringBuilder();
        for (String part : name.split("\\s+")) {
            if (!part.isEmpty() && initials.length() < 2) {
                initials.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return initials.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person other = (Person) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass().getSimpleName(), id);
    }

    @Override
    public String toString() {
        return getRole() + "{id=" + id + ", name='" + name + "', email='" + email + "'}";
    }
}
