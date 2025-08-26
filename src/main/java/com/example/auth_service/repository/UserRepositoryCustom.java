package com.example.auth_service.repository;

import com.example.auth_service.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserRepositoryCustom {
    Page<User> filterUsers(String firstName, String lastName, String email, String role, Pageable pageable);
}
