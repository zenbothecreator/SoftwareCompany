package com.example.softwarecompany.dto;

import com.example.softwarecompany.model.Developer;

public record DeveloperWorkload(Developer developer, int activeTasks, int capacity) {
    public int getLoadPercent() {
        return capacity == 0 ? 0 : Math.min(100, activeTasks * 100 / capacity);
    }

    public boolean isAvailable() {
        return activeTasks < capacity;
    }
}
