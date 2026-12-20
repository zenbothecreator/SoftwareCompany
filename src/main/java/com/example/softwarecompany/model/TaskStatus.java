package com.example.softwarecompany.model;

import java.util.EnumSet;
import java.util.Set;

public enum TaskStatus {
    TODO("To do"),
    IN_PROGRESS("In progress"),
    DONE("Done"),
    CANCELLED("Cancelled");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    public String getCssClass() { return "st-" + name().toLowerCase().replace('_', '-'); }

    public Set<TaskStatus> nextStatuses() {
        return switch (this) {
            case TODO -> EnumSet.of(IN_PROGRESS, CANCELLED);
            case IN_PROGRESS -> EnumSet.of(DONE, TODO, CANCELLED);
            case DONE, CANCELLED -> EnumSet.noneOf(TaskStatus.class);
        };
    }

    public boolean canTransitionTo(TaskStatus next) {
        return nextStatuses().contains(next);
    }

    public boolean isActive() {
        return this == TODO || this == IN_PROGRESS;
    }
}
