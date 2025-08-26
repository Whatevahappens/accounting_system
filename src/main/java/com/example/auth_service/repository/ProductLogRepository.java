package com.example.auth_service.repository;

import com.example.auth_service.model.ProductLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProductLogRepository extends MongoRepository<ProductLog, String>, ProductLogRepositoryCustom{
    List<ProductLog> findByAssignedEmployeeId(String employeeId);
    Optional<ProductLog> findByProductIdAndAssignedEmployeeIdAndEndDateIsNull(String productId, String employeeId);

}
