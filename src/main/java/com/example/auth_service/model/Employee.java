package com.example.auth_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document("employees")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee {
    @Id
    private String userid;
    private String firstName;
    private String lastName;
    private String email;
    private int phone;
    private String position;
    private Date birthDate;
    private Date createdAt;
    private String createdBy;
    private Date modifiedAt;
    private String modifiedBy;
}
