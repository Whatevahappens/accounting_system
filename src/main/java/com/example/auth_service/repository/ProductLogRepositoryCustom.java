package com.example.auth_service.repository;

import com.example.auth_service.model.ProductLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;

public interface ProductLogRepositoryCustom {
    Page<ProductLog> filterProductLogs(String status, String productId, String employeeId, Date start, Date end, Pageable pageable);
}

