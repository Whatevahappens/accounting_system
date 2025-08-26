package com.example.auth_service.dto;

import lombok.Data;

import java.util.Date;

@Data
public class RegisterRequest {
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private int phone;
    private String password;
    private Date birthDate;
}
