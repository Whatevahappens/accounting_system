package com.example.auth_service.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.sql.Array;
import java.util.Collection;
import java.util.Date;

@Document("role")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    public static final String ROLE_ADMIN = "ROLE_admin";
    public static final String ROLE_EMPLOYEE = "ROLE_employee";
    public static final String ROLE_USER = "ROLE_user";
    @Id
    private String id;
    private String name;
    private Collection<User> users;
    private Array permission;
    private String status;
    private Date createdAt;
    private String CreatedBy;
    private Date modifiedAt;
    private String modifiedBy;
}