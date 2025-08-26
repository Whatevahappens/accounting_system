package com.example.auth_service.dto;

import lombok.Data;

import java.util.Date;

@Data
public class AuthRequest {
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private int phone;
    private Date birthDate;
    private String password;
}
