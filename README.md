# Lab4 — Microservices (SDA)

A set of four independent Spring Boot microservices that share a MongoDB Atlas cluster but use separate databases. Each service runs on its own port and can be started simultaneously.

## Services Overview

| Service | Port | Database | Base Path |
|---------|------|----------|-----------|
| employee-service | 9001 | `employee_db` | `/employees` |
| customer-service | 9002 | `customer_db` | `/customers` |
| product-service | 9003 | `product_db` | `/products` |
| order-service | 9004 | `order_db` | `/orders` |

## Project Structure

```
Lab4/
├── README.md
├── employee-service/
├── customer-service/
├── product-service/
└── order-service/
```

Each service follows the same layered architecture:

```
entity → repository → service → controller
```

## Technology Stack

- Java 21
- Spring Boot 4.0.6
- Spring Data MongoDB
- Spring Web MVC
- Spring Cloud Netflix Eureka Client (registration disabled)
- Lombok
- Maven

## Entities

### Employee (`employee-service`)
| Field | Type |
|-------|------|
| id | String |
| name | String |
| designation | String |
| salary | double |

### Customer (`customer-service`)
| Field | Type |
|-------|------|
| id | String |
| name | String |
| address | String |
| age | int |

### Product (`product-service`)
| Field | Type |
|-------|------|
| id | String |
| name | String |
| description | String |
| price | double |

### Order (`order-service`)
| Field | Type |
|-------|------|
| id | String |
| customerId | String |
| productId | String |
| quantity | int |
| employeeId | String |
| orderDate | LocalDateTime |

The order service stores `customerId`, `productId`, and `employeeId` as plain string references. It does not share a database with the other services.

## Prerequisites

- **Java 21** (JDK)
- **Maven** (optional — each service includes the Maven wrapper `mvnw` / `mvnw.cmd`)
- **MongoDB Atlas** cluster with network access configured for your machine

## Configuration

Before running any service, update the MongoDB connection in each service's `src/main/resources/application.properties`:

```properties
spring.mongodb.uri=mongodb+srv://<username>:<password>@cluster0.7kmjsln.mongodb.net/?appName=Cluster0
spring.mongodb.database=<service_db>
```

Replace `<username>` and `<password>` with your Atlas credentials. Each service uses a different database name:

- employee-service → `employee_db`
- customer-service → `customer_db`
- product-service → `product_db`
- order-service → `order_db`

Port settings are in each service's `src/main/resources/application.yml`.

## Build

From any service directory:

```powershell
# Windows
.\mvnw.cmd compile

# Linux / macOS
./mvnw compile
```

## Run

Start each service in a separate terminal. All four can run at the same time on different ports.

```powershell
# Terminal 1 — Employee (port 9001)
cd employee-service
.\mvnw.cmd spring-boot:run

# Terminal 2 — Customer (port 9002)
cd customer-service
.\mvnw.cmd spring-boot:run

# Terminal 3 — Product (port 9003)
cd product-service
.\mvnw.cmd spring-boot:run

# Terminal 4 — Order (port 9004)
cd order-service
.\mvnw.cmd spring-boot:run
```

## API Endpoints

Each service exposes two endpoints: create (POST) and get by ID (GET).

### Employee Service (port 9001)

```
POST http://localhost:9001/employees/
GET  http://localhost:9001/employees/{id}
```

**Create employee — request body:**
```json
{
  "name": "Alice Johnson",
  "designation": "Software Engineer",
  "salary": 75000
}
```

### Customer Service (port 9002)

```
POST http://localhost:9002/customers/
GET  http://localhost:9002/customers/{id}
```

**Create customer — request body:**
```json
{
  "name": "Bob Smith",
  "address": "123 Main St, Springfield",
  "age": 30
}
```

### Product Service (port 9003)

```
POST http://localhost:9003/products/
GET  http://localhost:9003/products/{id}
```

**Create product — request body:**
```json
{
  "name": "Laptop",
  "description": "15-inch business laptop",
  "price": 999.99
}
```

### Order Service (port 9004)

```
POST http://localhost:9004/orders/
GET  http://localhost:9004/orders/{id}
```

**Create order — request body:**
```json
{
  "customerId": "cust-001",
  "productId": "prod-001",
  "quantity": 2,
  "employeeId": "emp-001",
  "orderDate": "2026-06-08T10:30:00"
}
```

## Example Workflow

1. Start all four services.
2. Create an employee via `POST /employees/`.
3. Create a customer via `POST /customers/`.
4. Create a product via `POST /products/`.
5. Create an order using the returned IDs from steps 2–4 via `POST /orders/`.
6. Retrieve any record with the corresponding `GET /{resource}/{id}` endpoint.

## Testing with curl

```bash
# Create a customer
curl -X POST http://localhost:9002/customers/ \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Bob Smith\",\"address\":\"123 Main St\",\"age\":30}"

# Get a customer by ID
curl http://localhost:9002/customers/<id>
```

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Port already in use | Stop the process on that port or change `server.port` in `application.yml` |
| MongoDB connection failure | Verify Atlas credentials, URI, and that your IP is whitelisted in Atlas Network Access |
| `mongoTemplate` bean error | Usually caused by invalid MongoDB URI or unreachable cluster |
| Build fails on Java version | Ensure JDK 21 is installed and active (`java -version`) |

## Notes

- Eureka client is included but registration is disabled (`register-with-eureka: false`).
- Services do not call each other over HTTP; the order service only stores foreign key IDs.
- CRUD is limited to create and read-by-id, matching the lab scope.
