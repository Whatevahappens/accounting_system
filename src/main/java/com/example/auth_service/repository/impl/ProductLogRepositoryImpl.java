package com.example.auth_service.repository.impl;

import com.example.auth_service.model.ProductLog;
import com.example.auth_service.repository.ProductLogRepositoryCustom;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.PageImpl;


import java.util.Date;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ProductLogRepositoryImpl implements ProductLogRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    @Override
    public Page<ProductLog> filterProductLogs(String status, String productId, String employeeId, Date start, Date end, Pageable pageable) {
        Criteria criteria = new Criteria();

        if (status != null) criteria.and("status").is(status);
        if (productId != null) criteria.and("productId").is(productId);
        if (employeeId != null) criteria.and("assignedEmployeeId").is(employeeId);
        if (start != null && end != null) criteria.and("startDate").gte(start).lte(end);

        Query query = new Query(criteria).with(pageable);

        List<ProductLog> logs = mongoTemplate.find(query, ProductLog.class);
        long count = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), ProductLog.class);

        return new PageImpl<>(logs, pageable, count);
    }
}
