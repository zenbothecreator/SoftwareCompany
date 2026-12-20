package com.example.softwarecompany.dto;

import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.model.TaskStatus;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardStats(
        long developers,
        long clients,
        long projects,
        long openTickets,
        BigDecimal revenue,
        BigDecimal activeBudget,
        double averageRating,
        Map<ProjectStatus, Long> projectsByStatus,
        Map<TaskStatus, Long> tasksByStatus,
        Map<Specialization, Long> developersBySpecialization) {
    public long totalTasks() {
        return tasksByStatus.values().stream().mapToLong(Long::longValue).sum();
    }

    public long maxDevelopersInSpecialization() {
        return developersBySpecialization.values().stream().mapToLong(Long::longValue).max().orElse(1);
    }

    public long completedProjects() {
        return projectsByStatus.getOrDefault(ProjectStatus.COMPLETED, 0L);
    }
}
