package com.example.auth_service.service;

import com.example.auth_service.model.Product;
import com.example.auth_service.model.ProductLog;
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

@Service
@RequiredArgsConstructor
public class ProductAggregationService {

    private final MongoTemplate mongoTemplate;
    private final ProductRepository productRepository;

    public List<Document> getProductWithCategoryAndLogs(int page, int size) {
        Date now = new Date();

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.lookup("category", "categoryId", "_id", "category"),
                Aggregation.lookup("productLog", "_id", "productId", "logs"),
                Aggregation.unwind("category", true),
                Aggregation.unwind("logs", true),

                // 🧮 Calculate milliseconds used
                Aggregation.addFields().addField("msUsed")
                        .withValue(
                                ArithmeticOperators.Subtract.valueOf((AggregationExpression) now).subtract("createdAt")
                        ).build(),

                // 📆 Convert ms to years/months
                Aggregation.addFields()
                        .addField("yearsUsed")
                        .withValue(
                                ArithmeticOperators.Divide.valueOf("msUsed")
                                        .divideBy(1000 * 60 * 60 * 24 * 365)
                        )
                        .addField("monthsUsed")
                        .withValue(
                                ArithmeticOperators.Divide.valueOf("msUsed")
                                        .divideBy(1000 * 60 * 60 * 24 * 30)
                        ).build(),

                // 💸 Depreciation & Amortization Calculations
                Aggregation.addFields()
                        .addField("depreciation")
                        .withValue(
                                ArithmeticOperators.Multiply.valueOf("yearsUsed")
                                        .multiplyBy(
                                                ArithmeticOperators.Divide.valueOf(
                                                        ArithmeticOperators.Multiply.valueOf("price").multiplyBy(0.9)
                                                ).divideBy(5)
                                        )
                        )
                        .addField("amortization")
                        .withValue(
                                ArithmeticOperators.Multiply.valueOf("monthsUsed")
                                        .multiplyBy(
                                                ArithmeticOperators.Divide.valueOf(
                                                        ArithmeticOperators.Multiply.valueOf("price").multiplyBy(0.9)
                                                ).divideBy(60)
                                        )
                        ).build(),

                // 📦 Select final fields
                Aggregation.project("_id", "name", "desc", "price")
                        .and("category.name").as("categoryName")
                        .and("logs.startDate").as("startDate")
                        .and("logs.status").as("status")
                        .and("depreciation").as("depreciation")
                        .and("amortization").as("amortization"),

                Aggregation.sort(Sort.by(Sort.Direction.DESC, "createdAt")),
                Aggregation.skip((long) page * size),
                Aggregation.limit(size)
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

        AggregationResults<Document> result = mongoTemplate.aggregate(aggregation, "product", Document.class);
        return result.getUniqueMappedResult();
    }
}
