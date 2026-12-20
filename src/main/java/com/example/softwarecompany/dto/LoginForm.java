package com.example.softwarecompany.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginForm {
    @NotBlank(message = "Required")
    private String username;

    @NotBlank(message = "Required")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
