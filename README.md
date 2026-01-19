# E-Commerce Backend API

A complete Spring Boot e-commerce backend system featuring product management, shopping cart functionality, order processing, and integrated payment handling with webhook support.

---

## Features

- **Product Management** - Create, list, and view products with stock tracking
- **Shopping Cart** - Add items, view cart contents, and clear cart
- **Order Processing** - Create orders from cart with automatic stock management
- **Payment Integration** - Mock payment service with asynchronous webhook callbacks
- **Order Status Tracking** - Real-time order status updates (CREATED → PAID/FAILED)
- **Input Validation** - Request validation with meaningful error messages
- **Exception Handling** - Global error handling with consistent API responses

---

## System Architecture

```
┌──────────────┐         ┌───────────────────┐         ┌─────────────────────┐
│   Client     │────────▶│  E-Commerce API   │────────▶│  Mock Payment       │
│  (Postman)   │  HTTP   │  (Port 8080)      │  HTTP   │  Service (8081)     │
└──────────────┘         └───────────────────┘         └─────────────────────┘
                                  │                               │
                                  │                               │
                                  │    ◀──── Webhook ─────────────┘
                                  │    (3s async callback)
                                  │
                                  ▼
                          ┌──────────────┐
                          │   MongoDB    │
                          │   Database   │
                          └──────────────┘
```

---

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MongoDB (local instance or MongoDB Atlas)

---

## Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/mohit-1710/Ecommerce_Backend.git
cd Ecommerce_Backend
```

### 2. Configure MongoDB

**Option A: Local MongoDB**
```bash
# Start MongoDB service
sudo systemctl start mongod  # Linux
brew services start mongodb-community  # macOS
net start MongoDB  # Windows
```

**Option B: MongoDB Atlas**
1. Create a free cluster at [MongoDB Atlas](https://www.mongodb.com/cloud/atlas)
2. Get your connection string
3. Update `src/main/resources/application.properties`:
   ```properties
   spring.data.mongodb.uri=mongodb+srv://<username>:<password>@cluster.mongodb.net/ecommerce
   ```

### 3. Build the Applications

```bash
# Build main application
./mvnw clean install

# Build mock payment service
cd mock-payment-service
./mvnw clean install
cd ..
```

### 4. Run the Services

**Terminal 1 - Mock Payment Service:**
```bash
cd mock-payment-service
./mvnw spring-boot:run
```
Service running on `http://localhost:8081`

**Terminal 2 - Main E-Commerce API:**
```bash
./mvnw spring-boot:run
```
Service running on `http://localhost:8080`

---

## API Reference

### Product Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/products` | Create a new product | `CreateProductRequest` |
| `GET` | `/api/products` | List all products | - |

**Example: Create Product**
```json
POST http://localhost:8080/api/products
Content-Type: application/json

{
  "name": "Gaming Laptop",
  "description": "High-performance laptop with RTX 4060",
  "price": 75000.0,
  "stock": 15
}
```

---

### Cart Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/cart/add` | Add item to cart | `AddToCartRequest` |
| `GET` | `/api/cart/{userId}` | View user's cart | - |
| `DELETE` | `/api/cart/{userId}/clear` | Clear user's cart | - |

**Example: Add to Cart**
```json
POST http://localhost:8080/api/cart/add
Content-Type: application/json

{
  "userId": "user123",
  "productId": "67890abcdef",
  "quantity": 2
}
```

---

### Order Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/orders` | Create order from cart | `CreateOrderRequest` |
| `GET` | `/api/orders/{orderId}` | Get order details | - |

**Example: Create Order**
```json
POST http://localhost:8080/api/orders
Content-Type: application/json

{
  "userId": "user123"
}
```

---

### Payment Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/payments/create` | Initiate payment | `PaymentRequest` |
| `POST` | `/api/webhooks/payment` | Payment webhook (internal) | `PaymentWebhookRequest` |

**Example: Create Payment**
```json
POST http://localhost:8080/api/payments/create
Content-Type: application/json

{
  "orderId": "order123",
  "amount": 150000.0
}
```

---

## Testing the Complete Flow

### Step-by-Step E-Commerce Journey

```bash
# Step 1: Create Products
POST /api/products
{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
# Response: Save the productId

# Step 2: Add Items to Cart
POST /api/cart/add
{
  "userId": "user123",
  "productId": "<productId>",
  "quantity": 2
}

# Step 3: View Cart
GET /api/cart/user123
# Verify items are in cart

# Step 4: Create Order
POST /api/orders
{
  "userId": "user123"
}
# Response: Order created with status "CREATED"
# Note: Cart is automatically cleared

# Step 5: Initiate Payment
POST /api/payments/create
{
  "orderId": "<orderId>",
  "amount": 100000.0
}
# Response: Payment status "PENDING"

# Step 6: Wait 3 Seconds
# Mock service processes payment and calls webhook

# Step 7: Verify Order Status
GET /api/orders/<orderId>
# Response: Order status "PAID", Payment status "SUCCESS"
```

---

## Database Schema

### Collections

| Collection | Purpose | Key Fields |
|------------|---------|------------|
| `users` | User accounts | id, username, email |
| `products` | Product catalog | id, name, price, stock |
| `cart_items` | Shopping cart items | id, userId, productId, quantity |
| `orders` | Order records | id, userId, totalAmount, status, items[] |
| `payments` | Payment transactions | id, orderId, amount, status |

### Order Status Flow

```
CREATED ──────▶ PAID      (Payment successful)
        └─────▶ FAILED    (Payment failed)
```

---

## Configuration

### Main Application (application.properties)

```properties
# Server Configuration
server.port=8080

# MongoDB Configuration
spring.data.mongodb.uri=mongodb://localhost:27017/ecommerce
spring.data.mongodb.database=ecommerce

# Mock Payment Service URL
payment.service.url=http://localhost:8081
```

### Mock Payment Service (mock-payment-service/application.properties)

```properties
# Server Configuration
server.port=8081

# Webhook Configuration
ecommerce.api.url=http://localhost:8080
```

---

## Troubleshooting

### MongoDB Connection Issues

**Problem:** `MongoTimeoutException` or connection refused

**Solutions:**
- Verify MongoDB is running: `sudo systemctl status mongod`
- Check connection string in `application.properties`
- Ensure database name matches configuration
- For Atlas: Whitelist your IP address

### Port Already in Use

**Problem:** `Port 8080 is already in use`

**Solutions:**
```bash
# Find process using port
lsof -i :8080  # macOS/Linux
netstat -ano | findstr :8080  # Windows

# Kill the process or change port in application.properties
server.port=8090
```

### Payment Webhook Not Triggered

**Problem:** Order status remains `CREATED` after payment

**Solutions:**
- Ensure mock payment service is running on port 8081
- Check logs for webhook errors
- Verify `payment.service.url` in main app configuration
- Wait at least 3 seconds after payment creation

---

## Project Structure

```
Ecommerce_Backend/
├── src/main/java/com/assignment/demo/
│   ├── controller/          # REST API endpoints
│   │   ├── ProductController.java
│   │   ├── CartController.java
│   │   ├── OrderController.java
│   │   ├── PaymentController.java
│   │   └── PaymentWebhookController.java
│   ├── service/             # Business logic layer
│   │   ├── ProductService.java
│   │   ├── CartService.java
│   │   ├── OrderService.java
│   │   └── PaymentService.java
│   ├── repository/          # Data access layer
│   │   ├── ProductRepository.java
│   │   ├── CartRepository.java
│   │   ├── OrderRepository.java
│   │   └── PaymentRepository.java
│   ├── model/               # Entity models
│   │   ├── Product.java
│   │   ├── CartItem.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   └── Payment.java
│   ├── dto/                 # Data transfer objects
│   ├── exception/           # Custom exceptions & handlers
│   └── config/              # Configuration classes
├── mock-payment-service/    # Separate payment service
│   └── src/main/java/com/assignment/payment/
│       ├── MockPaymentServiceApplication.java
│       └── MockPaymentController.java
└── pom.xml                  # Maven dependencies
```

---

## Assignment Checklist

- [x] Product APIs (Create, List)
- [x] Cart APIs (Add, View, Clear)
- [x] Order APIs (Create from cart, View order)
- [x] Payment Integration (Mock Service)
- [x] Webhook Handling (Async callbacks)
- [x] Order Status Updates (CREATED → PAID/FAILED)
- [x] Stock Management (Auto-decrement on order)
- [x] Cart Auto-Clear (After order creation)
- [x] Input Validation (Bean Validation)
- [x] Error Handling (Global exception handler)
- [x] Clean Code Structure (Controller → Service → Repository)

---

## Security Considerations

**Note:** This is a demonstration project for educational purposes.

For production deployment, consider implementing:
- Authentication and authorization (Spring Security + JWT)
- Rate limiting and throttling
- HTTPS/TLS encryption
- MongoDB authentication
- Webhook signature validation
- Request logging and monitoring
- API versioning

---

## License

This project is created for educational purposes as part of an in-class assignment.

---

## Author

**Mohit**  
GitHub: [@mohit-1710](https://github.com/mohit-1710)

---

## Acknowledgments

- Spring Boot Framework
- MongoDB
- Maven Build Tool
