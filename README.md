# Java Monolithic Application for APM Testing

This is a sample monolithic Java application built with Spring Boot and Maven, designed to demonstrate nested function calls across multiple service layers for APM (Application Performance Monitoring) tool visualization.

## Architecture

The application follows a layered architecture with nested service calls:

- **REST Controller Layer**: Accepts HTTP requests with various parameters
- **Service Layer**: Business logic with nested calls (Order -> Payment -> Inventory -> Notification)
- **Repository Layer**: Data access simulation

### Call Flow

```
OrderController.createOrder()
  └─> OrderService.processOrder()
      ├─> OrderService.validateOrder()
      ├─> OrderService.calculateTotal()
      └─> PaymentService.processPayment()
          ├─> PaymentService.validatePaymentMethod()
          ├─> PaymentService.authorizePayment()
          └─> InventoryService.checkInventory()
              ├─> InventoryService.reserveItems()
              ├─> InventoryService.updateStock()
              └─> NotificationService.sendOrderConfirmation()
                  ├─> NotificationService.sendPaymentReceipt()
                  └─> NotificationService.notifyInventoryUpdate()
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Building the Application

```bash
mvn clean install
```

## Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Create Order

Creates a new order and processes it through the entire workflow.

**Endpoint:** `POST /api/orders`

**Request Body:**
```json
{
  "customerId": "CUST-001",
  "productId": "PROD-001",
  "quantity": 2,
  "paymentMethod": "CREDIT_CARD"
}
```

**Example using curl:**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "productId": "PROD-001",
    "quantity": 2,
    "paymentMethod": "CREDIT_CARD"
  }'
```

**Success Response (201 Created):**
```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "COMPLETED",
  "totalAmount": 199.98,
  "message": "Order created successfully"
}
```

### Get Order

Retrieves order details by order ID.

**Endpoint:** `GET /api/orders/{orderId}`

**Example using curl:**
```bash
curl http://localhost:8080/api/orders/550e8400-e29b-41d4-a716-446655440000
```

**Success Response (200 OK):**
```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "CUST-001",
  "productId": "PROD-001",
  "quantity": 2,
  "totalAmount": 199.98,
  "status": "COMPLETED",
  "paymentMethod": "CREDIT_CARD",
  "createdAt": "2024-01-15T10:30:00"
}
```

## Valid Payment Methods

- `CREDIT_CARD`
- `DEBIT_CARD`
- `PAYPAL`
- `BANK_TRANSFER`

## APM Visualization

This application is designed to generate clear traces in APM tools. The nested function calls create a hierarchical trace structure that demonstrates:

1. **Level 1**: REST Controller entry point
2. **Level 2**: Service layer business logic
3. **Level 3**: Repository and notification operations

All methods include logging statements and simulated delays to make traces visible and meaningful in APM dashboards.

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/example/monolith/
│   │       ├── MonolithApplication.java
│   │       ├── controller/
│   │       │   └── OrderController.java
│   │       ├── service/
│   │       │   ├── OrderService.java
│   │       │   ├── PaymentService.java
│   │       │   ├── InventoryService.java
│   │       │   └── NotificationService.java
│   │       ├── repository/
│   │       │   ├── OrderRepository.java
│   │       │   └── InventoryRepository.java
│   │       └── model/
│   │           ├── Order.java
│   │           └── Payment.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

## Testing with Different Scenarios

### Successful Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "productId": "PROD-001",
    "quantity": 1,
    "paymentMethod": "CREDIT_CARD"
  }'
```

### Invalid Payment Method
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "productId": "PROD-001",
    "quantity": 1,
    "paymentMethod": "INVALID_METHOD"
  }'
```

### Missing Parameters
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "productId": "PROD-001"
  }'
```

## Notes

- The application includes simulated delays to make traces more visible in APM tools
- All methods use intuitive names that will appear clearly in APM dashboards
- Logging is configured at INFO level for better trace visibility
- The application uses in-memory storage (no database required)

