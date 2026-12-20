package com.example.softwarecompany.model;

import java.math.BigDecimal;

public interface Billable {
    BigDecimal getHourlyRate();

    default BigDecimal calculateCost(int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("hours must be positive");
        }
        return getHourlyRate().multiply(BigDecimal.valueOf(hours));
    }
}
