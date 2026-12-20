package com.example.softwarecompany.model;

public enum Specialization {
    BACKEND("Backend", "database", "APIs, databases and server-side business logic"),
    FRONTEND("Frontend", "monitor", "Responsive web interfaces and design systems"),
    MOBILE("Mobile", "smartphone", "Native and cross-platform iOS & Android apps"),
    DEVOPS("DevOps", "server", "Cloud infrastructure, CI/CD pipelines and monitoring"),
    QA("QA", "bug", "Manual and automated testing, quality assurance");

    private final String label;
    private final String icon;
    private final String description;

    Specialization(String label, String icon, String description) {
        this.label = label;
        this.icon = icon;
        this.description = description;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
    public String getDescription() { return description; }
}
