package com.example.softwarecompany.model;

import com.example.softwarecompany.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class Developer extends Person implements Comparable<Developer>, Billable {
    public static final Comparator<Developer> BY_NAME =
            Comparator.comparing(Developer::getName).thenComparing(Developer::getId,
                    Comparator.nullsLast(Comparator.naturalOrder()));
    public static final Comparator<Developer> BY_RATING =
            Comparator.comparingDouble(Developer::getRating).reversed().thenComparing(BY_NAME);
    public static final Comparator<Developer> BY_RATE =
            Comparator.comparing(Developer::getHourlyRate).thenComparing(BY_NAME);
    public static final Comparator<Developer> BY_EXPERIENCE =
            Comparator.comparingInt(Developer::getExperience).reversed().thenComparing(BY_NAME);
    public static final Comparator<Developer> BY_SPECIALIZATION_THEN_RATING =
            Comparator.comparing(Developer::getSpecialization).thenComparing(BY_RATING);

    private Specialization specialization;
    private int experience;
    private double rating;
    private BigDecimal hourlyRate;
    private String skills;

    public Developer(Long id, String name, String email, Specialization specialization,
                     int experience, double rating, BigDecimal hourlyRate, String skills) {
        super(id, name, email);
        setSpecialization(specialization);
        setExperience(experience);
        setRating(rating);
        setHourlyRate(hourlyRate);
        setSkills(skills);
    }

    @Override
    public String getRole() {
        return "Developer";
    }

    public Specialization getSpecialization() { return specialization; }

    public void setSpecialization(Specialization specialization) {
        if (specialization == null) {
            throw new ValidationException("Specialization is required");
        }
        this.specialization = specialization;
    }

    public int getExperience() { return experience; }

    public void setExperience(int experience) {
        if (experience < 0 || experience > 60) {
            throw new ValidationException("Experience must be between 0 and 60 years");
        }
        this.experience = experience;
    }

    public double getRating() { return rating; }

    public void setRating(double rating) {
        if (rating < 0 || rating > 5) {
            throw new ValidationException("Rating must be between 0 and 5, got " + rating);
        }
        this.rating = Math.round(rating * 10) / 10.0;
    }

    @Override
    public BigDecimal getHourlyRate() { return hourlyRate; }

    public void setHourlyRate(BigDecimal hourlyRate) {
        if (hourlyRate == null || hourlyRate.signum() <= 0) {
            throw new ValidationException("Hourly rate must be greater than 0");
        }
        this.hourlyRate = hourlyRate.setScale(2, RoundingMode.HALF_UP);
    }

    public String getSkills() { return skills; }

    public void setSkills(String skills) {
        this.skills = skills == null ? "" : skills.trim();
    }

    public List<String> getSkillList() {
        return Arrays.stream(skills.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public SeniorityLevel getLevel() {
        return SeniorityLevel.fromExperience(experience);
    }

    @Override
    public int compareTo(Developer other) {
        return BY_NAME.compare(this, other);
    }

    @Override
    public String toString() {
        return String.format("Developer{id=%d, name='%s', %s, exp=%d, rating=%.1f, rate=$%s/h}",
                getId(), getName(), specialization, experience, rating, hourlyRate);
    }
}
