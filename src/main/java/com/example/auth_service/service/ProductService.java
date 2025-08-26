// --- Updated for Product Numbering, Depreciation/Amortization, Transfer API, and Aggregation Support ---
package com.example.auth_service.service;

import com.example.auth_service.model.Employee;
import com.example.auth_service.model.Product;
import com.example.auth_service.model.ProductLog;
import com.example.auth_service.repository.EmployeeRepository;
import com.example.auth_service.repository.ProductLogRepository;
import com.example.auth_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductLogRepository productLogRepository;
    private final EmployeeRepository employeeRepository;
    private final MongoTemplate mongoTemplate;

    public Product createProduct(Product product, String createdBy) {
        product.setNumber(generateUniqueProductNumber());
        product.setCreatedAt(new Date());
        product.setCreatedBy(createdBy);
        return productRepository.save(product);
    }

    private long generateUniqueProductNumber() {
        Random random = new Random();
        long number;
        do {
            number = 100000 + random.nextInt(900000); // 6-digit number
        } while (productRepository.findByNumber(number).isPresent());
        return number;
    }

    public ProductLog assignProductToEmployee(String productId, String employeeId, String status, String assignedBy) {
        Optional<Product> productOpt = productRepository.findById(productId);
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (productOpt.isEmpty() || employeeOpt.isEmpty()) {
            throw new RuntimeException("Product or Employee not found");
        }

        ProductLog log = ProductLog.builder()
                .productId(productId)
                .assignedEmployeeId(employeeId)
                .startDate(new Date())
                .status(status)
                .createdAt(new Date())
                .createdBy(assignedBy)
                .build();

        return productLogRepository.save(log);
    }

    public ProductLog transferProduct(String productId, String fromEmployeeId, String toEmployeeId, String modifiedBy) {
        ProductLog activeLog = productLogRepository.findByProductIdAndAssignedEmployeeIdAndEndDateIsNull(productId, fromEmployeeId)
                .orElseThrow(() -> new RuntimeException("Active log not found"));

        activeLog.setEndDate(new Date());
        activeLog.setModifiedAt(new Date());
        activeLog.setModifiedBy(modifiedBy);
        productLogRepository.save(activeLog);

        ProductLog newLog = ProductLog.builder()
                .productId(productId)
                .assignedEmployeeId(toEmployeeId)
                .startDate(new Date())
                .status("Transferred")
                .createdAt(new Date())
                .createdBy(modifiedBy)
                .build();

        return productLogRepository.save(newLog);
    }

    public double calculateDepreciation(Product product, int yearsUsed) {
        double depreciation = (product.getPrice() * 0.9) / 5;
        return depreciation * yearsUsed;
    }

    public double calculateAmortization(Product product, int monthsUsed) {
        double amort = (product.getPrice() * 0.9) / 60;
        return amort * monthsUsed;
    }

    public List<Document> getProductWithCategoryAndLogs(int page, int size) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.lookup("category", "categoryId", "_id", "category"),
                Aggregation.lookup("productLog", "_id", "productId", "logs"),
                Aggregation.unwind("category", true),
                Aggregation.unwind("logs", true),
                Aggregation.addFields().addField("categoryName").withValue("$category.name").build(),
                Aggregation.project("_id", "name", "desc", "price", "categoryName")
                        .and("logs.startDate").as("startDate")
                        .and("logs.status").as("status"),
                Aggregation.sort(Sort.by(Sort.Direction.DESC, "createdAt")),
                Aggregation.skip((long) page * size),
                Aggregation.limit(size),
                Aggregation.project().andExclude("category", "logs")
        );

        return mongoTemplate.aggregate(aggregation, "product", Document.class).getMappedResults();
    }

    public List<Product> searchProductByName(String name, Pageable pageable) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("name").regex(name, "i")),
                Aggregation.sort(Sort.by("createdAt").descending()),
                Aggregation.skip(pageable.getOffset()),
                Aggregation.limit(pageable.getPageSize())
        );

        return mongoTemplate.aggregate(aggregation, "product", Product.class).getMappedResults();
    }
    public Document getProductDetails(String productId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(org.springframework.data.mongodb.core.query.Criteria.where("_id").is(productId)),
                Aggregation.lookup("category", "categoryId", "_id", "category"),
                Aggregation.lookup("productLog", "_id", "productId", "logs"),
                Aggregation.unwind("category", true),
                Aggregation.project("_id", "name", "desc", "price")
                        .and("category.name").as("categoryName")
                        .and("logs").as("logs")
        );
        System.out.println("Product ID received: " + productId);
        return mongoTemplate.aggregate(aggregation, "product", Document.class).getUniqueMappedResult();
    }
}
