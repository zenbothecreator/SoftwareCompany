package com.example.softwarecompany.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Admin admin, int maxActiveTasksPerDeveloper) {
    public record Admin(String username, String password) {
    }
}
