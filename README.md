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

### Option 1: Command line (Maven wrapper)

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

### Option 2: IntelliJ IDEA Education Edition

1. **Open the project**
   - Launch IntelliJ IDEA Education Edition.
   - Go to **File → Open** and select the `Lab4` folder.
   - When prompted, choose **Open as Project** (or **Trust Project** if asked).

2. **Import Maven modules**
   - IntelliJ should detect all four Maven projects (`employee-service`, `customer-service`, `product-service`, `order-service`) automatically.
   - If Maven import does not start, open the **Maven** tool window (**View → Tool Windows → Maven**) and click the refresh icon on each service.
   - Wait for dependencies to download and indexing to finish.

3. **Set the JDK**
   - Go to **File → Project Structure → Project**.
   - Set **SDK** to **Java 21**. If Java 21 is not listed, click **Add SDK → Download JDK** and select version 21.

4. **Configure MongoDB** (required before running)
   - In each service, open `src/main/resources/application.properties`.
   - Replace the placeholder `username:password` with your MongoDB Atlas credentials.

5. **Run each microservice**
   - Navigate to the main application class in each service:
     - `employee-service` → `EmployeeServiceApplication.java`
     - `customer-service` → `CustomerServiceApplication.java`
     - `product-service` → `ProductServiceApplication.java`
     - `order-service` → `OrderServiceApplication.java`
   - Right-click the file and select **Run '…Application'**.
   - Repeat for all four services. Each opens in its own **Run** tab.

6. **Run multiple services at once**
   - After the first service is running, use **Run → Run…** (or the green play button) to start the remaining application classes.
   - All four services must be running before testing the order API, since orders reference employee, customer, and product IDs.

7. **Verify startup**
   - Check the **Run** console for each service. You should see messages like `Tomcat initialized with port 9001` (or 9002, 9003, 9004).
   - If a service fails to start, check the Troubleshooting section below.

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
  "id": "emp-001",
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
  "id": "cust-001",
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
  "id": "prod-001",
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
  "id": "order-001",
  "customerId": "cust-001",
  "productId": "prod-001",
  "quantity": 2,
  "employeeId": "emp-001",
  "orderDate": "2026-06-08T10:30:00"
}
```

## Example Workflow

1. Start all four services (command line or IntelliJ IDEA).
2. Create an employee via `POST /employees/` using `"id": "emp-001"`.
3. Create a customer via `POST /customers/` using `"id": "cust-001"`.
4. Create a product via `POST /products/` using `"id": "prod-001"`.
5. Create an order via `POST /orders/` using `"id": "order-001"` and the IDs from steps 2–4.
6. Retrieve any record with the corresponding `GET /{resource}/{id}` endpoint (e.g. `GET /customers/cust-001`).

## Testing with Postman

### Setup

1. Download and install [Postman](https://www.postman.com/downloads/).
2. Ensure all four microservices are running.
3. In Postman, click **New → HTTP Request** to create a request.

### General steps for each request

1. Select the HTTP method (**POST** or **GET**).
2. Enter the full URL (e.g. `http://localhost:9002/customers/`).
3. For **POST** requests:
   - Open the **Body** tab.
   - Select **raw**.
   - Choose **JSON** from the format dropdown.
   - Paste the JSON body from the examples below.
4. Click **Send**.
5. Check the response in the lower panel. A successful create returns the saved object with all fields.

### Postman requests to create

**1. Create Employee**
- Method: `POST`
- URL: `http://localhost:9001/employees/`
- Body:
```json
{
  "id": "emp-001",
  "name": "Alice Johnson",
  "designation": "Software Engineer",
  "salary": 75000
}
```

**2. Create Customer**
- Method: `POST`
- URL: `http://localhost:9002/customers/`
- Body:
```json
{
  "id": "cust-001",
  "name": "Bob Smith",
  "address": "123 Main St, Springfield",
  "age": 30
}
```

**3. Create Product**
- Method: `POST`
- URL: `http://localhost:9003/products/`
- Body:
```json
{
  "id": "prod-001",
  "name": "Laptop",
  "description": "15-inch business laptop",
  "price": 999.99
}
```

**4. Create Order** (run after steps 1–3)
- Method: `POST`
- URL: `http://localhost:9004/orders/`
- Body:
```json
{
  "id": "order-001",
  "customerId": "cust-001",
  "productId": "prod-001",
  "quantity": 2,
  "employeeId": "emp-001",
  "orderDate": "2026-06-08T10:30:00"
}
```

### Postman requests to retrieve by ID

| Method | URL |
|--------|-----|
| GET | `http://localhost:9001/employees/emp-001` |
| GET | `http://localhost:9002/customers/cust-001` |
| GET | `http://localhost:9003/products/prod-001` |
| GET | `http://localhost:9004/orders/order-001` |

For GET requests, no body is needed. Click **Send** and verify the response matches the record you created.

### Optional: Save as a Postman Collection

1. Click **Save** on each request and name it (e.g. "Create Employee", "Get Customer by ID").
2. Group all requests into a collection named **Lab4 Microservices** for easy re-testing.

## Testing with curl

```bash
# Create a customer
curl -X POST http://localhost:9002/customers/ \
  -H "Content-Type: application/json" \
  -d "{\"id\":\"cust-001\",\"name\":\"Bob Smith\",\"address\":\"123 Main St\",\"age\":30}"

# Get a customer by ID
curl http://localhost:9002/customers/cust-001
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
