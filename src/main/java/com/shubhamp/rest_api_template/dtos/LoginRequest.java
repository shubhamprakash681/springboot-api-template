package com.shubhamp.rest_api_template.dtos;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;

}
