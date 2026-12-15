package com.autoxpress.app.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Form DTO for Sign In (/login) using @Valid @ModelAttribute + BindingResult.
 */
public class LoginDto {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
