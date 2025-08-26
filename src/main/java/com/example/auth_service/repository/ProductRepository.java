package com.example.auth_service.repository;

import com.example.auth_service.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends MongoRepository<Product, String>, ProductRepositoryCustom {
    Optional<Object> findByNumber(long number);
    Page<Product> findByCategoryId(String categoryId, Pageable pageable);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByCreatedBy(String createdBy);
    List<Product> findByCategoryId(String categoryId);

}
