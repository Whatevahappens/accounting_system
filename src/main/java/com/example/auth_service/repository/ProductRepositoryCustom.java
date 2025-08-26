package com.example.auth_service.repository;

import com.example.auth_service.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepositoryCustom {
    Page<Product> filterProducts(String name, String desc, String categoryId, Pageable pageable);
}
