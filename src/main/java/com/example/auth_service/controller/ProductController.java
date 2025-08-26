package com.example.auth_service.controller;

import com.example.auth_service.model.Product;
import com.example.auth_service.repository.ProductRepository;
import com.example.auth_service.security.JwtService;
import com.example.auth_service.service.ProductAggregationService;
import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepo;
    private final JwtService jwtService;
    private final ProductAggregationService aggregationService;

    public ProductController(ProductRepository productRepo, JwtService jwtService, ProductAggregationService aggregationService) {
        this.productRepo = productRepo;
        this.jwtService = jwtService;
        this.aggregationService = aggregationService;
    }

    @Secured({"ROLE_admin", "ROLE_employee", "ROLE_user"})
    @GetMapping
    public List<Product> getAll(@RequestParam(defaultValue = "0") int page) {
        Pageable pageable = PageRequest.of(page, 10);
        return productRepo.findAll(pageable).getContent();
    }

    @Secured({"ROLE_admin", "ROLE_employee"})
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Product product) {
        product.setCreatedAt(new Date());
        Product saved = productRepo.save(product);
        String token = jwtService.generateProductToken(saved);
        return ResponseEntity.ok(token);
    }

    @Secured({"ROLE_admin", "ROLE_employee"})
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        productRepo.deleteById(id);
        return ResponseEntity.ok("Deleted");
    }

    @Secured("ROLE_admin")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Product updated) {
        updated.setModifiedAt(new Date());
        updated.setId(id);
        return ResponseEntity.ok(productRepo.save(updated));
    }
    @GetMapping("/filter")
    public ResponseEntity<Page<Product>> filterProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String desc,
            @RequestParam(required = false) String categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort
    ) {
        Sort sortObj = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        return ResponseEntity.ok(productRepo.filterProducts(name, desc, categoryId, pageable));
    }
    @Secured({"ROLE_admin", "ROLE_employee", "ROLE_user"})
    @GetMapping("/details/{productId}")
    public ResponseEntity<?> getProductDetails(@PathVariable String productId) {
        Document details = aggregationService.getProductDetails(productId);
        if (details == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(details);
    }
}

