package com.example.softwarecompany.dto;

import com.example.softwarecompany.model.Client;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClientForm {
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @NotBlank(message = "E-mail is required")
    @Email(message = "Enter a valid e-mail")
    private String email;

    @Size(max = 100, message = "Company must be at most 100 characters")
    private String company;

    @Size(max = 30, message = "Phone must be at most 30 characters")
    private String phone;

    private String password;

    public static ClientForm from(Client c) {
        ClientForm form = new ClientForm();
        form.name = c.getName();
        form.email = c.getEmail();
        form.company = c.getCompany();
        form.phone = c.getPhone();
        return form;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
