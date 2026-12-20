package com.example.softwarecompany.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class Client extends Person {
    private String company;
    private String phone;
    private String passwordHash;

    public Client(Long id, String name, String email, String company, String phone) {
        super(id, name, email);
        setCompany(company);
        setPhone(phone);
    }

    @Override
    public String getRole() {
        return "Client";
    }

    public String getCompany() { return company; }

    public void setCompany(String company) {
        this.company = company == null || company.isBlank() ? null : company.trim();
    }

    public String getPhone() { return phone; }

    public void setPhone(String phone) {
        this.phone = phone == null || phone.isBlank() ? null : phone.trim();
    }

    @JsonIgnore
    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getDisplayCompany() {
        return company != null ? company : getName();
    }

    @Override
    public String toString() {
        return "Client{id=" + getId() + ", name='" + getName() + "', company='" + company + "'}";
    }
}
