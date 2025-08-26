package com.example.auth_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document("product_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductLog {
    @Id
    private String id;
    private String productId;
    private String assignedEmployeeId;
    private Date startDate;
    private Date endDate;
    private String status;
    private Date createdAt;
    private String createdBy;
    private Date modifiedAt;
    private String modifiedBy;
}

