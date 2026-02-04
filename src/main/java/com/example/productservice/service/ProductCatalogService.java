package com.example.productservice.service;

import com.example.productservice.config.AwsProperties;
import com.example.productservice.model.Product;
import com.example.productservice.model.ProductRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanResponse;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductCatalogService {

    private static final Logger log = LoggerFactory.getLogger(ProductCatalogService.class);

    private final DynamoDbClient dynamoDbClient;
    private final SqsClient sqsClient;
    private final AwsProperties properties;

    public ProductCatalogService(DynamoDbClient dynamoDbClient, SqsClient sqsClient, AwsProperties properties) {
        this.dynamoDbClient = dynamoDbClient;
        this.sqsClient = sqsClient;
        this.properties = properties;
    }

    public Product createProduct(ProductRequest request) {
        String id = UUID.randomUUID().toString();
        Instant createdAt = Instant.now();
        Product product = new Product(id, request.getName(), request.getCategory(), request.getPrice(), createdAt);

        Map<String, AttributeValue> item = Map.of(
                "id", AttributeValue.builder().s(product.getId()).build(),
                "name", AttributeValue.builder().s(product.getName()).build(),
                "category", AttributeValue.builder().s(product.getCategory()).build(),
                "price", AttributeValue.builder().n(product.getPrice().toPlainString()).build(),
                "createdAt", AttributeValue.builder().s(product.getCreatedAt().toString()).build()
        );

        dynamoDbClient.putItem(PutItemRequest.builder()
                .tableName(properties.getDynamodb().getTableName())
                .item(item)
                .build());
        log.info("Stored product {} in DynamoDB table {}", id, properties.getDynamodb().getTableName());

        if (properties.getSqs().getQueueUrl() != null) {
            sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(properties.getSqs().getQueueUrl())
                    .messageBody("Created product " + id)
                    .build());
            log.info("Published product {} notification to SQS", id);
        }

        return product;
    }

    public Optional<Product> findProduct(String id) {
        GetItemRequest request = GetItemRequest.builder()
                .tableName(properties.getDynamodb().getTableName())
                .key(Map.of("id", AttributeValue.builder().s(id).build()))
                .build();
        Map<String, AttributeValue> item = dynamoDbClient.getItem(request).item();
        if (item == null || item.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(mapToProduct(item));
    }

    public List<Product> listProducts() {
        ScanRequest request = ScanRequest.builder()
                .tableName(properties.getDynamodb().getTableName())
                .limit(25)
                .build();
        ScanResponse response = dynamoDbClient.scan(request);
        List<Product> products = new ArrayList<>();
        for (Map<String, AttributeValue> item : response.items()) {
            products.add(mapToProduct(item));
        }
        return products;
    }

    private Product mapToProduct(Map<String, AttributeValue> item) {
        Product product = new Product();
        product.setId(item.get("id").s());
        product.setName(item.get("name").s());
        product.setCategory(item.get("category").s());
        product.setPrice(new BigDecimal(item.get("price").n()));
        product.setCreatedAt(Instant.parse(item.get("createdAt").s()));
        return product;
    }
}
