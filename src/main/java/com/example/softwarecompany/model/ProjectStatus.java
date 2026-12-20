package com.example.softwarecompany.model;

import java.util.EnumSet;
import java.util.Set;

public enum ProjectStatus {
    PENDING("Pending approval"),
    ACTIVE("In progress"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    ProjectStatus(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    public String getCssClass() { return "st-" + name().toLowerCase(); }

    public Set<ProjectStatus> nextStatuses() {
        return switch (this) {
            case PENDING -> EnumSet.of(ACTIVE, CANCELLED);
            case ACTIVE -> EnumSet.of(COMPLETED, CANCELLED);
            case COMPLETED, CANCELLED -> EnumSet.noneOf(ProjectStatus.class);
        };
    }

    public boolean canTransitionTo(ProjectStatus next) {
        return nextStatuses().contains(next);
    }

    public boolean isClosed() {
        return this == COMPLETED || this == CANCELLED;
    }
}
