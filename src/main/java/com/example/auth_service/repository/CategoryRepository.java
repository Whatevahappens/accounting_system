package com.example.auth_service.repository;

import com.example.auth_service.model.Category;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends MongoRepository<Category, String>, CategoryRepositoryCustom {
    Optional<Category> findByNameIgnoreCase(String name);
    List<Category> findByNameContainingIgnoreCase(String name);
    List<Category> findByCreatedBy(String createdBy);

}