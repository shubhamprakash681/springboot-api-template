package com.shubhamp.rest_api_template.dtos;

import com.shubhamp.rest_api_template.entity.Role;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "username is required")
    private String username;

    @NotBlank(message = "password is required")
    private String password;

    private Role role = Role.USER;
}
