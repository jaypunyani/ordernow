# E-commerce microservices

Six standalone Spring Boot 3.5.9 applications use Spring MVC, Bean Validation, Lombok, Spring Data JPA and Hibernate. Each owns its Maven build, Flyway history and PostgreSQL database. Controllers accept request DTOs, services run local transactions and mappers return response DTOs. IDs across services are opaque references. Clients supply order item snapshots. No service calls another or automatically changes another service's state.

| Service | Port | Database | Business tables | API base |
|---|---:|---|---|---|
| Customer | 8081 | customer_db | customers | /api/customers |
| Product | 8082 | product_db | products | /api/products |
| Inventory | 8083 | inventory_db | inventory, stock_reservations | /api/inventory |
| Order | 8084 | order_db | orders, order_items | /api/orders |
| Payment | 8085 | payment_db | payments | /api/payments |
| Shipping | 8086 | shipping_db | shipments | /api/shipments |

## Local startup

Install JDK 17, Maven 3.9+, Docker with Compose v2 and curl. Run from this directory. Set JAVA_HOME to your JDK 17 installation and check that Maven reports Java 17. On macOS with a registered JDK use `export JAVA_HOME=$(/usr/libexec/java_home -v 17)`.

```sh
mvn -version
export DB_USER=shop
export DB_PASSWORD="$(openssl rand -hex 20)"
export DB_PORT=5432
docker compose -f infrastructure/docker-compose.yml up -d --wait
```

Keep the credentials for subsequent runs. Compose runs init-db.sql only on a new volume. Each application needs the same exported values in its shell. DB_HOST defaults to localhost. Choose another DB_PORT before starting Compose if 5432 is occupied.

Run any individual command below in the configured shell. To run several together append ` &` to each command in that shell or use separate terminals with the same environment.

```sh
mvn -f customer-service/pom.xml spring-boot:run
mvn -f product-service/pom.xml spring-boot:run
mvn -f inventory-service/pom.xml spring-boot:run
mvn -f order-service/pom.xml spring-boot:run
mvn -f payment-service/pom.xml spring-boot:run
mvn -f shipping-service/pom.xml spring-boot:run
```

For a standalone jar run `mvn -f order-service/pom.xml clean package` then `java -jar order-service/target/order-service-1.0.0.jar`. Substitute any service name. Flyway runs before Hibernate validates the schema. Check GET /actuator/health on each port. Stop foreground applications with Ctrl+C and run `docker compose -f infrastructure/docker-compose.yml down` to stop PostgreSQL while retaining data.

## REST reference

Paths below are relative to the API base in the table. The base itself has no trailing slash. Collections accept zero-based page and size (default 10, maximum 100) and return content and page metadata. Creation returns 201, other successful operations return 200. Errors include status and message. Invalid input returns 400, missing records 404 and conflicting operations 409.

- Customers — POST and GET base, GET and PUT /{id}, POST /{id}/deactivate. PUT replaces details using the creation body. Email is stored lowercase.
- Products — POST and GET base, GET and PUT /{id}, POST /{id}/activate and /{id}/deactivate. PUT replaces details. SKU is stored uppercase. Description is optional.
- Inventory — POST base, GET /{productId}, POST /{productId}/stock with quantity, POST /{productId}/reservations with orderId and quantity, POST /{productId}/reservations/{orderId}/release or /confirm. Writes lock the product row. Each order/product pair can reserve once. Release restores availability and confirmation consumes held units.
- Orders — POST and GET base, optional GET filter ?customerId=1, GET /{id}, PATCH /{id}/status, POST /{id}/cancel. PENDING → INVENTORY_RESERVED → PAYMENT_COMPLETED → CONFIRMED. Any pre-confirmation stage can also end in CANCELLED or FAILED.
- Payments — POST base, GET /{id}, GET base with required ?orderId=1, POST /{id}/refund. Failed attempts can be retried. One successful payment per order, including after refund. Refunds are full and final.
- Shipments — POST base, GET /{id}, GET /order/{orderId} for latest attempt, PATCH /{id}/status, POST /{id}/cancel. CREATED → SHIPPED → DELIVERED. Only unshipped active shipments may be cancelled or failed. A partial unique index allows one active shipment per order.

Payment and shipment simulation completes synchronously. Set simulateFailure to true to create a FAILED record. Monetary inputs accept up to 12 integer digits and two decimals.

## Manual examples

Use the returned IDs in subsequent calls. Examples assume empty databases. These calls are independent and do not coordinate a checkout.

```sh
post() { curl -sS -H 'Content-Type: application/json' -d "$2" "http://localhost:$1"; echo; }
post 8081/api/customers '{"firstName":"Sam","lastName":"Das","email":"sam@example.com","phoneNumber":"1234567890","address":"12 Park Road"}'
post 8082/api/products '{"name":"Tea","sku":"TEA01","category":"Food","price":4.25}'
post 8083/api/inventory '{"productId":1,"availableQuantity":10}'
post 8084/api/orders '{"customerId":1,"items":[{"productId":1,"productNameSnapshot":"Tea","quantity":2,"unitPrice":4.25},{"productId":2,"productNameSnapshot":"Milk","quantity":1,"unitPrice":2}]}'
post 8083/api/inventory/1/reservations '{"orderId":1,"quantity":2}'
post 8083/api/inventory/1/reservations/1/confirm '{}'
curl -X PATCH -H 'Content-Type: application/json' -d '{"status":"INVENTORY_RESERVED"}' http://localhost:8084/api/orders/1/status
post 8085/api/payments '{"orderId":1,"amount":10.50,"paymentMethod":"CARD","simulateFailure":false}'
post 8085/api/payments/1/refund '{}'
post 8086/api/shipments '{"orderId":1,"shippingAddress":"12 Park Road","simulateFailure":true}'
curl 'http://localhost:8084/api/orders?customerId=1&page=0&size=5'
```
