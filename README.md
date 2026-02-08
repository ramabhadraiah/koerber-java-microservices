# Koerber Java Microservices

Inventory and Order microservices for e-commerce.

## Prerequisites

- Java 17 (or Java 8+)
- Maven 3.6+

## Build

```bash
mvn clean install
```

## Run

Start Inventory Service first (port 8081):

```bash
mvn spring-boot:run -pl inventory-service
```

Then start Order Service (port 8080):

```bash
mvn spring-boot:run -pl order-service
```

## API

### Inventory Service (http://localhost:8081)

**GET /inventory/{productId}** - Returns batches sorted by expiry date

```bash
curl http://localhost:8081/inventory/1001
```

**POST /inventory/update** - Updates inventory after order

```json
{"productId": 1002, "productName": "Smartphone", "quantity": 5, "batchIds": null}
```

### Order Service (http://localhost:8080)

**POST /order** - Place order

```json
{"productId": 1002, "quantity": 3}
```

## Tests

```bash
mvn test
```

Or per service: `mvn test -pl inventory-service` / `mvn test -pl order-service`
