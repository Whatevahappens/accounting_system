package com.example.auth_service.repository.impl;

import com.example.auth_service.model.Category;
import com.example.auth_service.repository.CategoryRepositoryCustom;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CategoryRepositoryImpl implements CategoryRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    @Override
    public Page<Category> filterCategories(String name, Pageable pageable) {
        Criteria criteria = new Criteria();
        if (name != null) {
            criteria = Criteria.where("name").regex(name, "i");
        }

        Query query = new Query(criteria).with(pageable);

        List<Category> list = mongoTemplate.find(query, Category.class);
        long count = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), Category.class);

        return new PageImpl<>(list, pageable, count);
    }
}
