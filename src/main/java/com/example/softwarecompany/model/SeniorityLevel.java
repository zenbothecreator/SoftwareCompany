package com.example.softwarecompany.model;

public enum SeniorityLevel {
    JUNIOR("Junior"),
    MIDDLE("Middle"),
    SENIOR("Senior"),
    LEAD("Lead");

    private final String label;

    SeniorityLevel(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    public static SeniorityLevel fromExperience(int years) {
        if (years < 2) return JUNIOR;
        if (years < 5) return MIDDLE;
        if (years < 8) return SENIOR;
        return LEAD;
    }
}
