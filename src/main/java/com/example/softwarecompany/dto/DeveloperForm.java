package com.example.softwarecompany.dto;

import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Specialization;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class DeveloperForm {
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @NotBlank(message = "E-mail is required")
    @Email(message = "Enter a valid e-mail")
    private String email;

    @NotNull(message = "Choose a specialization")
    private Specialization specialization = Specialization.BACKEND;

    @Min(value = 0, message = "Experience cannot be negative")
    @Max(value = 60, message = "Experience must be at most 60 years")
    private int experience;

    @DecimalMin(value = "0.0", message = "Rating must be between 0 and 5")
    @DecimalMax(value = "5.0", message = "Rating must be between 0 and 5")
    private double rating = 4.0;

    @NotNull(message = "Hourly rate is required")
    @DecimalMin(value = "1.0", message = "Hourly rate must be at least $1")
    private BigDecimal hourlyRate = BigDecimal.valueOf(20);

    @Size(max = 255, message = "Skills must be at most 255 characters")
    private String skills = "";

    public static DeveloperForm from(Developer d) {
        DeveloperForm form = new DeveloperForm();
        form.name = d.getName();
        form.email = d.getEmail();
        form.specialization = d.getSpecialization();
        form.experience = d.getExperience();
        form.rating = d.getRating();
        form.hourlyRate = d.getHourlyRate();
        form.skills = d.getSkills();
        return form;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Specialization getSpecialization() { return specialization; }
    public void setSpecialization(Specialization specialization) { this.specialization = specialization; }
    public int getExperience() { return experience; }
    public void setExperience(int experience) { this.experience = experience; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
}
