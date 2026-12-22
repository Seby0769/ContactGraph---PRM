package org.example.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class UserRequest_DTO {
    @NotBlank
    String username;
    @NotBlank
    String password;

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
