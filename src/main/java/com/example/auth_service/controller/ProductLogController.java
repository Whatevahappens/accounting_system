package com.example.auth_service.controller;

import com.example.auth_service.dto.ProductAssignRequest;
import com.example.auth_service.model.Product;
import com.example.auth_service.model.ProductLog;
import com.example.auth_service.repository.ProductLogRepository;
import com.example.auth_service.repository.ProductRepository;
import com.example.auth_service.security.JwtService;
import com.example.auth_service.service.ProductLogService;
import com.example.auth_service.service.ProductService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productlogs")
@RequiredArgsConstructor
public class ProductLogController {
    private final ProductLogRepository productLogRepository;
    private final JwtService jwtService;
    private final ProductService productService;
    private final ProductRepository productRepository;
    private final ProductLogService productLogService;

    @Secured("ROLE_admin")
    @PostMapping
    public ResponseEntity<?> assignProduct(@RequestBody ProductLog log) {
        log.setStartDate(new Date());
        productLogRepository.save(log);
        return ResponseEntity.ok("Product assigned to employee");
    }

    @Secured("ROLE_employee")
    @GetMapping("/mine")
    public List<ProductLog> myLogs(Principal principal) {
        return productLogRepository.findByAssignedEmployeeId(principal.getName());
    }

    @Secured({"ROLE_admin", "ROLE_employee"})
    @PutMapping("/{id}")
    public ResponseEntity<?> updateLog(@PathVariable String id, @RequestBody ProductLog updated) {
        ProductLog log = productLogRepository.findById(id).orElseThrow();
        log.setStatus(updated.getStatus());
        log.setEndDate(new Date());
        productLogRepository.save(log);
        return ResponseEntity.ok("Log updated");
    }

    @Secured("ROLE_admin")
    @GetMapping
    public List<ProductLog> getAllLogs(@RequestParam(defaultValue = "0") int page) {
        Pageable pageable = PageRequest.of(page, 2);
        return productLogRepository.findAll(pageable).getContent();
    }

    @Secured("ROLE_admin")
    @PostMapping("/from-token")
    public ResponseEntity<?> assignUsingToken(@RequestBody ProductAssignRequest request) {
        Claims claims = jwtService.parseProductToken(request.getProductToken());

        ProductLog log = ProductLog.builder()
                .productId(claims.get("id", String.class))
                .assignedEmployeeId(request.getEmployeeId())
                .startDate(new Date())
                .status("assigned")
                .build();

        productLogRepository.save(log);
        return ResponseEntity.ok("Product assigned via token.");
    }
    @Secured("ROLE_admin")
    @PostMapping("/transfer")
    public ResponseEntity<ProductLog> transferProduct(@RequestBody Map<String, String> body) {
        String productId = body.get("productId");
        String fromEmployeeId = body.get("fromEmployeeId");
        String toEmployeeId = body.get("toEmployeeId");
        String modifiedBy = body.get("modifiedBy");

        ProductLog log = productService.transferProduct(productId, fromEmployeeId, toEmployeeId, modifiedBy);
        return ResponseEntity.ok(log);
    }
    @Secured({"ROLE_admin", "ROLE_employee", "ROLE_user"})
    @GetMapping("/depreciation")
    public ResponseEntity<Double> calculateDepreciation(
            @RequestParam String productId,
            @RequestParam int yearsUsed
    ) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        double depreciation = productService.calculateDepreciation(product, yearsUsed);
        return ResponseEntity.ok(depreciation);
    }

    @Secured({"ROLE_admin", "ROLE_employee", "ROLE_user"})
    @GetMapping("/amortization")
    public ResponseEntity<Double> calculateAmortization(
            @RequestParam String productId,
            @RequestParam int monthsUsed
    ) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        double amort = productService.calculateAmortization(product, monthsUsed);
        return ResponseEntity.ok(amort);
    }
    @Secured({"ROLE_admin", "ROLE_employee"})
    @GetMapping("/filter")
    public Page<ProductLog> filterLogs(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String productId,
            @RequestParam(required = false) String employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return productLogService.filterLogs(status, productId, employeeId, startDate, endDate, page, size, sortBy, direction);
    }
}
