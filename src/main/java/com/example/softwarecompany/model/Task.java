package com.example.softwarecompany.model;

import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.exception.ValidationException;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Task {
    private Long id;
    private final Project project;
    private Developer developer;
    private String title;
    private String description;
    private int estimatedHours;
    private BigDecimal cost;
    private TaskStatus status = TaskStatus.TODO;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public Task(Long id, Project project, Developer developer, String title, String description,
                int estimatedHours, BigDecimal cost) {
        if (project == null) {
            throw new ValidationException("Task must belong to a project");
        }
        this.id = id;
        this.project = project;
        this.developer = developer;
        setTitle(title);
        this.description = description == null ? "" : description.trim();
        setEstimatedHours(estimatedHours);
        this.cost = cost;
    }

    public static Task create(Project project, Developer developer, String title,
                              String description, int estimatedHours) {
        Objects.requireNonNull(developer, "developer");
        if (estimatedHours <= 0) {
            throw new ValidationException("Estimated hours must be greater than 0");
        }
        return new Task(null, project, developer, title, description, estimatedHours,
                developer.calculateCost(estimatedHours));
    }

    public void changeStatus(TaskStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidOperationException(
                    "Task \"" + title + "\" cannot move from " + status.getLabel() + " to " + next.getLabel());
        }
        this.status = next;
        this.completedAt = next == TaskStatus.DONE ? LocalDateTime.now() : null;
    }

    public boolean isActive() {
        return status.isActive();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @JsonIgnore
    public Project getProject() { return project; }

    public Long getProjectId() { return project.getId(); }

    public String getProjectName() { return project.getName(); }

    public Developer getDeveloper() { return developer; }

    public String getTitle() { return title; }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ValidationException("Task title must not be empty");
        }
        this.title = title.trim();
    }

    public String getDescription() { return description; }

    public int getEstimatedHours() { return estimatedHours; }

    private void setEstimatedHours(int estimatedHours) {
        if (estimatedHours <= 0 || estimatedHours > 1000) {
            throw new ValidationException("Estimated hours must be between 1 and 1000");
        }
        this.estimatedHours = estimatedHours;
    }

    public BigDecimal getCost() { return cost; }

    public TaskStatus getStatus() { return status; }

    public void setStatus(TaskStatus status) { this.status = Objects.requireNonNull(status); }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task other = (Task) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Task{id=" + id + ", title='" + title + "', project=" + project.getName()
                + ", developer=" + (developer == null ? "-" : developer.getName())
                + ", " + estimatedHours + "h, status=" + status + "}";
    }
}
