# E-Commerce Backend API

Complete Spring Boot e-commerce backend system with product management, shopping cart, order processing, and payment integration via webhooks.

## 🚀 Features

- ✅ Product Management (Create, List, View)
- ✅ Shopping Cart (Add, View, Clear)
- ✅ Order Processing (Create from cart, View order)
- ✅ Payment Integration with Mock Service
- ✅ Webhook Callbacks for Payment Status
- ✅ Automatic Order Status Updates
- ✅ Stock Management
- ✅ Input Validation
- ✅ Error Handling

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- MongoDB (local instance or MongoDB Atlas)

## 🛠️ Setup Instructions

### 1. MongoDB Setup

**Option A: Local MongoDB**
- Install MongoDB from https://www.mongodb.com/try/download/community
- Start MongoDB service
- Default connection: `mongodb://localhost:27017`

**Option B: MongoDB Atlas**
- Create free account at https://www.mongodb.com/cloud/atlas
- Create a cluster
- Get connection string
- Update `application.properties` with your connection string

### 2. Build the Main Application

```bash
cd "c:\Users\abhig\Downloads\demo (1)\Class_Assignment"
./mvnw clean install
```

### 3. Build the Mock Payment Service

```bash
cd mock-payment-service
./mvnw clean install
cd ..
```

## 🏃 Running the Applications

### Start MongoDB (if using local)

```bash
# Windows
net start MongoDB

# macOS/Linux
sudo systemctl start mongod
```

### Start Mock Payment Service (Terminal 1)

```bash
cd mock-payment-service
./mvnw spring-boot:run
```

The mock payment service will start on **port 8081**.

### Start Main Application (Terminal 2)

```bash
./mvnw spring-boot:run
```

The main application will start on **port 8080**.

## 📚 API Endpoints

### Product APIs

#### Create Product
```http
POST http://localhost:8080/api/products
Content-Type: application/json

{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
```

#### List Products
```http
GET http://localhost:8080/api/products
```

### Cart APIs

#### Add to Cart
```http
POST http://localhost:8080/api/cart/add
Content-Type: application/json

{
  "userId": "user123",
  "productId": "{{productId}}",
  "quantity": 2
}
```

#### View Cart
```http
GET http://localhost:8080/api/cart/user123
```

#### Clear Cart
```http
DELETE http://localhost:8080/api/cart/user123/clear
```

### Order APIs

#### Create Order
```http
POST http://localhost:8080/api/orders
Content-Type: application/json

{
  "userId": "user123"
}
```

#### Get Order
```http
GET http://localhost:8080/api/orders/{{orderId}}
```

### Payment APIs

#### Create Payment
```http
POST http://localhost:8080/api/payments/create
Content-Type: application/json

{
  "orderId": "{{orderId}}",
  "amount": 100000.0
}
```

## 🧪 Testing Flow

### Complete E-Commerce Flow

1. **Create Products**
   ```bash
   POST /api/products (Laptop, Mouse, Keyboard)
   ```

2. **Add Items to Cart**
   ```bash
   POST /api/cart/add (2x Laptop)
   POST /api/cart/add (1x Mouse)
   ```

3. **View Cart**
   ```bash
   GET /api/cart/user123
   ```

4. **Create Order**
   ```bash
   POST /api/orders
   # Order status: CREATED
   # Cart is cleared automatically
   ```

5. **Create Payment**
   ```bash
   POST /api/payments/create
   # Payment status: PENDING
   ```

6. **Wait 3 Seconds**
   ```
   Mock service processes payment...
   Webhook is automatically called
   ```

7. **Verify Order Status**
   ```bash
   GET /api/orders/{orderId}
   # Order status: PAID
   # Payment status: SUCCESS
   ```

## 🏗️ Architecture

```
┌─────────────┐         ┌──────────────────┐         ┌────────────────────┐
│   Client    │────────▶│  E-Commerce API  │────────▶│ Mock Payment       │
│  (Postman)  │         │  (Port 8080)     │         │ Service (8081)     │
└─────────────┘         └──────────────────┘         └────────────────────┘
                                │                              │
                                │                              │
                                │    ◀────Webhook─────────────┘
                                │    (3 second delay)
                                │
                                ▼
                        ┌──────────────┐
                        │   MongoDB    │
                        │   Database   │
                        └──────────────┘
```

## 📊 Database Collections

- **users** - User information
- **products** - Product catalog
- **cart_items** - Shopping cart items
- **orders** - Order records with embedded items
- **payments** - Payment transactions

## 🔄 Order Flow

1. User adds items to cart → `cart_items` collection
2. User creates order → Order created with status `CREATED`
3. Stock is reduced from products
4. Cart is cleared
5. User initiates payment → Payment created with status `PENDING`
6. Mock service waits 3 seconds
7. Mock service calls webhook with `SUCCESS`
8. Order status → `PAID`, Payment status → `SUCCESS`

## 🎯 Assignment Checklist

- [x] Product APIs (Create, List)
- [x] Cart APIs (Add, View, Clear)
- [x] Order APIs (Create, View)
- [x] Payment Integration (Mock Service)
- [x] Webhook Handling
- [x] Order Status Updates
- [x] Clean Code Structure
- [ ] Postman Collection Export
- [ ] Testing Complete Flow

## 🐛 Troubleshooting

### MongoDB Connection Error
- Ensure MongoDB is running
- Check connection string in `application.properties`
- Verify database name

### Port Already in Use
- Change port in `application.properties`
- Kill process using the port

### Payment Webhook Not Working
- Ensure both services are running
- Check logs for errors
- Verify mock service URL in `application.properties`

## 📝 Notes

- The mock payment service simulates a 3-second payment processing delay
- All IDs are auto-generated by MongoDB
- Stock is automatically managed during order creation
- Cart is automatically cleared after order creation

## 👨‍💻 Author

Assignment submission by [Your Name]
