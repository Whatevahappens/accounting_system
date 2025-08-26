package com.example.auth_service.repository.impl;

import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepositoryCustom;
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
public class UserRepositoryImpl implements UserRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    @Override
    public Page<User> filterUsers(String firstName, String lastName, String email, String role, Pageable pageable) {
        List<Criteria> criteriaList = new ArrayList<>();

        if (firstName != null) criteriaList.add(Criteria.where("firstName").regex(firstName, "i"));
        if (lastName != null) criteriaList.add(Criteria.where("lastName").regex(lastName, "i"));
        if (email != null) criteriaList.add(Criteria.where("email").regex(email, "i"));
        if (role != null) criteriaList.add(Criteria.where("role").is(role));

        Criteria criteria = new Criteria();
        if (!criteriaList.isEmpty()) criteria = new Criteria().andOperator(criteriaList.toArray(new Criteria[0]));

        Query query = new Query(criteria).with(pageable);

        List<User> list = mongoTemplate.find(query, User.class);
        long count = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), User.class);

        return new PageImpl<>(list, pageable, count);
    }
}
