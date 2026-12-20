package com.example.softwarecompany.dto;

import com.example.softwarecompany.model.Specialization;

import java.math.BigDecimal;

public record SpecializationSummary(Specialization specialization, long developers, BigDecimal minRate) {
}
