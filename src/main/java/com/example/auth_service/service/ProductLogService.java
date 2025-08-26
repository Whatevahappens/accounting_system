package com.example.auth_service.service;

import com.example.auth_service.model.ProductLog;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductLogService {

    private final MongoTemplate mongoTemplate;

    public Page<ProductLog> filterLogs(String status, String productId, String employeeId,
                                       Date startDate, Date endDate,
                                       int page, int size, String sortBy, String direction) {

        Criteria criteria = new Criteria();

        if (status != null) criteria.and("status").is(status);
        if (productId != null) criteria.and("productId").is(productId);
        if (employeeId != null) criteria.and("assignedEmployeeId").is(employeeId);
        if (startDate != null && endDate != null) {
            criteria.and("startDate").gte(startDate).lte(endDate);
        }

        Query query = new Query(criteria);
        query.with(PageRequest.of(page, size,
                direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending()));

        long total = mongoTemplate.count(query, ProductLog.class);
        List<ProductLog> logs = mongoTemplate.find(query, ProductLog.class);

        return new PageImpl<>(logs, PageRequest.of(page, size), total);
    }
}

