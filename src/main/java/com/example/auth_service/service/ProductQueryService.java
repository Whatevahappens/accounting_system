package com.example.auth_service.service;

import com.example.auth_service.model.Category;
import com.example.auth_service.model.Product;
import com.example.auth_service.repository.CategoryRepository;
import com.example.auth_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductQueryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public Page<Product> getProductsByCategory(String name, int page, int size) {
        Category category = categoryRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return productRepository.findByCategoryId(category.getId(), pageable);
    }
}

