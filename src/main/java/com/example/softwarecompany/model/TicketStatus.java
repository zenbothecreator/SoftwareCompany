package com.example.softwarecompany.model;

public enum TicketStatus {
    OPEN("Open"),
    ASSIGNED("Assigned"),
    REJECTED("Rejected");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    public String getCssClass() { return "st-" + name().toLowerCase(); }
}
