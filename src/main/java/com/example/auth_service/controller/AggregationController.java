package com.example.auth_service.controller;

import com.example.auth_service.service.ProductAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aggregated")
@RequiredArgsConstructor
public class AggregationController {

    private final ProductAggregationService aggregationService;

    @GetMapping("/products")
    public ResponseEntity<?> getProductDetails(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(aggregationService.getProductWithCategoryAndLogs(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchProducts(@RequestParam String name,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(aggregationService.searchProductByName(name, pageable));
    }
}
