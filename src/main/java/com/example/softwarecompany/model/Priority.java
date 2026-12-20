package com.example.softwarecompany.model;

public enum Priority {
    CRITICAL("Critical"),
    HIGH("High"),
    NORMAL("Normal"),
    LOW("Low");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    public String getCssClass() { return "prio-" + name().toLowerCase(); }
}
