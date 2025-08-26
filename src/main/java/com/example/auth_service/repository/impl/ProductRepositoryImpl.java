package com.example.auth_service.repository.impl;

import com.example.auth_service.model.Product;
import com.example.auth_service.repository.ProductRepositoryCustom;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryImpl implements ProductRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    @Override
    public Page<Product> filterProducts(String name, String desc, String categoryId, Pageable pageable) {
        List<Criteria> criteriaList = new ArrayList<>();

        if (name != null) criteriaList.add(Criteria.where("name").regex(name, "i"));
        if (desc != null) criteriaList.add(Criteria.where("desc").regex(desc, "i"));
        if (categoryId != null) criteriaList.add(Criteria.where("categoryId").is(categoryId));

        Criteria criteria = new Criteria();
        if (!criteriaList.isEmpty()) criteria = new Criteria().andOperator(criteriaList.toArray(new Criteria[0]));

        Query query = new Query(criteria).with(pageable);

        List<Product> list = mongoTemplate.find(query, Product.class);
        long count = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), Product.class);

        return new PageImpl<>(list, pageable, count);
    }
}
