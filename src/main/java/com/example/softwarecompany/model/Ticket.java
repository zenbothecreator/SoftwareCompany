package com.example.softwarecompany.model;

import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.exception.ValidationException;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Objects;

public class Ticket implements Comparable<Ticket> {
    private static final Comparator<Ticket> QUEUE_ORDER = Comparator
            .comparing(Ticket::getPriority)
            .thenComparing(Ticket::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Ticket::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    private Long id;
    private final Project project;
    private String title;
    private String description;
    private Specialization specialization;
    private Priority priority;
    private TicketStatus status = TicketStatus.OPEN;
    private Long taskId;
    private LocalDateTime createdAt;

    public Ticket(Long id, Project project, String title, String description,
                  Specialization specialization, Priority priority) {
        if (project == null) {
            throw new ValidationException("Ticket must belong to a project");
        }
        if (title == null || title.isBlank()) {
            throw new ValidationException("Ticket title must not be empty");
        }
        this.id = id;
        this.project = project;
        this.title = title.trim();
        this.description = description == null ? "" : description.trim();
        this.specialization = Objects.requireNonNull(specialization, "specialization");
        this.priority = Objects.requireNonNull(priority, "priority");
    }

    public void markAssigned(Long taskId) {
        requireOpen();
        this.taskId = Objects.requireNonNull(taskId);
        this.status = TicketStatus.ASSIGNED;
    }

    public void reject() {
        requireOpen();
        this.status = TicketStatus.REJECTED;
    }

    public boolean isOpen() {
        return status == TicketStatus.OPEN;
    }

    private void requireOpen() {
        if (!isOpen()) {
            throw new InvalidOperationException("Ticket #" + id + " is already " + status.getLabel().toLowerCase());
        }
    }

    @Override
    public int compareTo(Ticket other) {
        return QUEUE_ORDER.compare(this, other);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @JsonIgnore
    public Project getProject() { return project; }

    public Long getProjectId() { return project.getId(); }
    public String getProjectName() { return project.getName(); }
    public String getClientName() { return project.getClient().getDisplayCompany(); }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Specialization getSpecialization() { return specialization; }
    public Priority getPriority() { return priority; }

    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = Objects.requireNonNull(status); }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ticket other = (Ticket) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Ticket{id=" + id + ", " + priority + ", " + specialization + ", '" + title
                + "', project=" + project.getName() + ", status=" + status + "}";
    }
}
