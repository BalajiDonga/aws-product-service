# Product Service (Spring Boot + AWS)

This repository contains a Spring Boot microservice that exposes REST APIs for managing a catalog of products stored in Amazon DynamoDB. Each product creation also emits a lightweight event to an Amazon SQS queue so downstream systems can react asynchronously.

## Features

- Java 21 + Spring Boot 3 REST API (`/api/products`)
- DynamoDB persistence using the AWS SDK v2 client
- SQS notification published for every creation event
- Actuator endpoints for health/metrics (`/actuator/health`, `/actuator/metrics`)
- Configuration via `application.yml` or environment variables

## Project layout

```
Downloads/aws-product-service
├── build.gradle
├── gradlew / gradlew.bat
├── src
│   ├── main/java/com/example/productservice
│   │   ├── ProductServiceApplication.java
│   │   ├── config
│   │   │   ├── AwsClientConfig.java
│   │   │   └── AwsProperties.java
│   │   ├── controller/ProductController.java
│   │   ├── model/{Product,ProductRequest}.java
│   │   └── service/ProductCatalogService.java
│   └── main/resources/application.yml
```

## Configuration

Set the following properties before running locally or deploying:

| Property | Description |
| --- | --- |
| `aws.region` | AWS region (e.g. `us-east-1`). |
| `aws.dynamodb.table-name` | DynamoDB table with the partition key `id` (String). |
| `aws.sqs.queue-url` | SQS queue URL for product events. Optional; omit if you do not want notifications. |

Credentials are resolved automatically via the default AWS credential chain (env vars, AWS profiles, IAM roles, etc.).

## Build & run

```bash
cd ~/Downloads/aws-product-service
./gradlew bootRun
```

### Example API calls

Create a product:

```bash
curl -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Sample","category":"Books","price":12.99}'
```

Retrieve a product:

```bash
curl http://localhost:8080/api/products/{id}
```

List products:

```bash
curl http://localhost:8080/api/products
```

## Testing

The project uses Spring Boot’s testing starter. Run unit tests with:

```bash
./gradlew test
```

## Next steps

- Secure the APIs with IAM/JWT/OAuth depending on your environment.
- Add request tracing/structured logging (e.g., AWS X-Ray, OpenTelemetry).
- Expand the AWS footprint (SNS notifications, EventBridge events, etc.).
