# Cosmo Cats Intergalactic Marketplace

Cosmo Cats Intergalactic Marketplace is a REST API for a space-themed online store, built with Java 25 and Spring Boot. It combines a searchable product catalog, inventory and order management, sales reporting, and asynchronous order submission through Apache Kafka.

## Catalog, inventory, and orders

The API supports creating and managing products and categories. Catalog queries support search, filtering, sorting, and both page-based and cursor-based pagination. Products can be archived while preserving their purchase history.

The `/api/v1/orders` API handles order creation, updates to order items, and cancellations. Each operation updates the order and its associated stock levels in a single database transaction. Database locks protect inventory when concurrent requests update the same product.

## Sales reporting

The reporting API provides data on popular products, sales by category, revenue, the most active customers, and products with no sales. Reports are generated from order history, which records the price paid for each item at the time of purchase.

## Asynchronous order submission

The separate `POST /orders` endpoint accepts an order and publishes an Avro-encoded `order-placed` event to Kafka. Once Kafka acknowledges the event, the API returns `202 Accepted` with the order ID. A consumer then stores the event in PostgreSQL. Avro schemas are managed through Schema Registry.

## Database and testing

PostgreSQL stores customers, categories, products, orders, and order items. Spring Data JPA handles data access, and Liquibase manages versioned schema migrations, constraints, and indexes.

Integration tests use Testcontainers to run PostgreSQL and Embedded Kafka to verify the event flow. GitHub Actions runs the Maven build and tests, and JaCoCo measures code coverage.

## Getting started

You need JDK 25 and a running Docker installation. From the repository root, start PostgreSQL, Kafka, and Schema Registry, then run the application.

~~~powershell
docker compose up -d --wait
.\mvnw.cmd spring-boot:run
~~~

Run the test suite and generate the coverage report with:

~~~powershell
.\mvnw.cmd clean verify
~~~

The JaCoCo report is available at `target/site/jacoco/index.html`.
