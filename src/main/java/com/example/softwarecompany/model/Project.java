package com.example.softwarecompany.model;

import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Project {
    private Long id;
    private String name;
    private String description;
    private Client client;
    private BigDecimal budget;
    private ProjectStatus status = ProjectStatus.PENDING;
    private LocalDate deadline;
    private LocalDateTime createdAt;

    private final Set<Developer> team = new LinkedHashSet<>();
    private final List<Task> tasks = new ArrayList<>();

    public Project(Long id, String name, String description, Client client,
                   BigDecimal budget, LocalDate deadline) {
        if (client == null) {
            throw new ValidationException("Project must belong to a client");
        }
        this.id = id;
        this.client = client;
        setName(name);
        setDescription(description);
        setBudget(budget);
        this.deadline = deadline;
    }

    public Set<Developer> getTeam() {
        return Collections.unmodifiableSet(team);
    }

    public void addMember(Developer developer) {
        team.add(Objects.requireNonNull(developer));
    }

    public void removeMember(Developer developer) {
        team.remove(developer);
    }

    public boolean hasMember(Long developerId) {
        return team.stream().anyMatch(d -> d.getId().equals(developerId));
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public void addTask(Task task) {
        tasks.add(Objects.requireNonNull(task));
    }

    public void changeStatus(ProjectStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidOperationException(
                    "Project cannot move from " + status.getLabel() + " to " + next.getLabel());
        }
        this.status = next;
    }

    public int getProgress() {
        long relevant = tasks.stream().filter(t -> t.getStatus() != TaskStatus.CANCELLED).count();
        if (relevant == 0) {
            return status == ProjectStatus.COMPLETED ? 100 : 0;
        }
        long done = tasks.stream().filter(t -> t.getStatus() == TaskStatus.DONE).count();
        return (int) Math.round(done * 100.0 / relevant);
    }

    public BigDecimal getCommittedCost() {
        return tasks.stream()
                .filter(t -> t.getStatus() != TaskStatus.CANCELLED)
                .map(Task::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getSpentCost() {
        return tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .map(Task::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getRemainingBudget() {
        return budget.subtract(getCommittedCost());
    }

    public int getBudgetUsagePercent() {
        return getCommittedCost().multiply(BigDecimal.valueOf(100))
                .divide(budget, 0, RoundingMode.HALF_UP).min(BigDecimal.valueOf(100)).intValue();
    }

    public boolean canAfford(BigDecimal cost) {
        return getRemainingBudget().compareTo(cost) >= 0;
    }

    public long countTasks(TaskStatus taskStatus) {
        return tasks.stream().filter(t -> t.getStatus() == taskStatus).count();
    }

    public long getDoneTaskCount() {
        return countTasks(TaskStatus.DONE);
    }

    public long getPlannedTaskCount() {
        return tasks.stream().filter(t -> t.getStatus() != TaskStatus.CANCELLED).count();
    }

    public boolean hasActiveTasks() {
        return tasks.stream().anyMatch(t -> t.getStatus().isActive());
    }

    public boolean isOverdue() {
        return status == ProjectStatus.ACTIVE && deadline != null && deadline.isBefore(LocalDate.now());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Project name must not be empty");
        }
        this.name = name.trim();
    }

    public String getDescription() { return description; }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public Client getClient() { return client; }

    public BigDecimal getBudget() { return budget; }

    public void setBudget(BigDecimal budget) {
        if (budget == null || budget.signum() <= 0) {
            throw new ValidationException("Budget must be greater than 0");
        }
        this.budget = budget.setScale(2, RoundingMode.HALF_UP);
    }

    public ProjectStatus getStatus() { return status; }

    public void setStatus(ProjectStatus status) { this.status = Objects.requireNonNull(status); }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Project other = (Project) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Project{id=" + id + ", name='" + name + "', client=" + client.getDisplayCompany()
                + ", status=" + status + ", budget=" + budget + "}";
    }
}
