package com.example.auth_service.controller;

import com.example.auth_service.model.Category;
import com.example.auth_service.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepo;

    public CategoryController(CategoryRepository categoryRepo) {
        this.categoryRepo = categoryRepo;
    }

    @Secured({"ROLE_admin", "ROLE_employee"})
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Category category, Principal principal) {
        category.setCreatedAt(new Date());
        category.setCreatedBy(principal.getName());
        return ResponseEntity.ok(categoryRepo.save(category));
    }

    @Secured({"ROLE_admin", "ROLE_employee", "ROLE_user"})
    @GetMapping
    public List<Category> getAll(@RequestParam(defaultValue = "0") int page) {
        Pageable pageable = PageRequest.of(page, 10);
        return categoryRepo.findAll(pageable).getContent();
    }

    @Secured("ROLE_admin")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Category category, Principal principal) {
        category.setId(id);
        category.setModifiedAt(new Date());
        category.setModifiedBy(principal.getName());
        return ResponseEntity.ok(categoryRepo.save(category));
    }

    @Secured("ROLE_admin")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        categoryRepo.deleteById(id);
        return ResponseEntity.ok("Category deleted");
    }
    @GetMapping("/filter")
    public ResponseEntity<Page<Category>> filterCategories(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort
    ) {
        Sort sortObj = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        return ResponseEntity.ok(categoryRepo.filterCategories(name, pageable));
    }

}
