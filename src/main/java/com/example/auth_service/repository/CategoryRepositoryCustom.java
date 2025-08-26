package com.example.auth_service.repository;

import com.example.auth_service.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryRepositoryCustom {
    Page<Category> filterCategories(String name, Pageable pageable);
}
