package com.example.auth_service.dto;

import lombok.Data;

@Data
public class ProductAssignRequest {
    private String productToken;
    private String employeeId;
}
