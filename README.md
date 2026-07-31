# Inventory Booking Service 🚀

A high-performance, distributed flash sale e-commerce platform built with **Spring Boot 3** and **Java 21**. This microservice manages inventory, bookings, orders, and payments with real-time event streaming and distributed caching.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Features](#features)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Contributing](#contributing)
- [License](#license)

---

## 🎯 Overview

The **Inventory Booking Service** is a robust backend system designed for managing flash sale events with high concurrency. It handles:

- **User Management** - Authentication, authorization, and profile management
- **Product Inventory** - Real-time inventory tracking with distributed locking
- **Booking System** - Reserve products during flash sales
- **Order Processing** - Complete order lifecycle management
- **Payment Integration** - Secure payment processing and logging
- **Event-Driven Architecture** - Asynchronous order notifications via Kafka
- **Caching & Performance** - Redis for high-speed data access
- **Audit Logging** - MongoDB for immutable audit trails

---

## 🛠️ Tech Stack

### Backend Framework
- **Java 21** - Latest LTS version with performance improvements
- **Spring Boot 3.5.6** - Modern, lightweight Spring framework
- **Spring MVC** - RESTful API development
- **Spring Security** - Authentication & authorization

### Database & Storage
- **MySQL 8.0** - Primary relational database
  - User management
  - Product catalog
  - Inventory tracking
  - Orders & Bookings
  - Payments
  
- **MongoDB** - NoSQL document store
  - Order audit logs
  - Payment transaction logs
  
- **Redis 7** - In-memory data store
  - Session caching
  - Distributed caching
  - Rate limiting

### Messaging & Streaming
- **Apache Kafka 7.5.0** - Event streaming platform
  - Order event notifications
  - Async processing
  - Event sourcing
  
- **Zookeeper** - Kafka coordination

### Security & Utilities
- **JWT (JJWT 0.11.5)** - JSON Web Token authentication
- **Redisson 3.27.2** - Distributed locking for inventory operations
- **Lombok** - Boilerplate code reduction
- **Spring Validation** - Input validation & constraints
- **Spring Mail** - Email notifications

### Build & Deployment
- **Maven 3.9** - Dependency management & build automation
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────┐
│                   REST API Layer                         │
│    (AuthController, UserController, ProductController)  │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│         JWT Authentication Filter & Security             │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│             Service Layer                                │
│  (AuthService, BookingService, OrderService, etc.)      │
└──────┬──────────────────┬──────────────────────┬────────┘
       │                  │                      │
       ▼                  ▼                      ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────────┐
│   MySQL DB   │  │   MongoDB    │  │  Redis Cache     │
│   (Primary)  │  │  (Audit)     │  │  (Session/Cache) │
└──────────────┘  └──────────────┘  └────────┬─────────┘
                                             │
                                    ┌────────▼────────┐
                                    │ Redisson Locks  │
                                    │ (Distributed)   │
                                    └─────────────────┘

┌──────────────────────────────────────────────────────────┐
│          Kafka Event Streaming                           │
│  NotificationConsumer → Email Service → User Emails     │
└──────────────────────────────────────────────────────────┘
```

---

## ✨ Features

### 1. **User Management**
- User registration & login
- JWT token-based authentication
- Role-based access control (ADMIN, USER)
- Profile management

### 2. **Product Management**
- Create, read, update, delete products
- Product search with specifications
- Category and inventory tracking

### 3. **Inventory Management**
- Real-time inventory tracking
- Distributed locking to prevent overselling
- Low stock alerts
- Flash sale inventory allocation

### 4. **Booking System**
- Reserve products during flash sales
- Automatic booking expiration
- Booking status tracking (PENDING, CONFIRMED, CANCELLED)

### 5. **Order Processing**
- Complete order lifecycle (PENDING → CONFIRMED → SHIPPED → DELIVERED)
- Multiple order items
- Order history tracking
- Audit logging in MongoDB

### 6. **Payment Integration**
- Multiple payment methods
- Payment status tracking (PENDING, SUCCESS, FAILED)
- Payment logging & auditing
- Transaction history

### 7. **Event-Driven Architecture**
- Kafka topics for order events
- Asynchronous email notifications
- Real-time event streaming
- Order created event publishing

### 8. **Security**
- JWT token authentication
- Secure password storage (Spring Security)
- Role-based authorization
- CORS and CSRF protection

### 9. **Performance & Caching**
- Redis caching for frequently accessed data
- Distributed session management
- Cache invalidation strategies

### 10. **Monitoring & Auditing**
- Order audit logs in MongoDB
- Payment transaction logs
- Error tracking & logging
- API error responses with error codes

---

## 📁 Project Structure

```
inventory-booking-service/
├── src/
│   ├── main/
│   │   ├── java/com/flashsale/inventory_booking_service/
│   │   │   ├── controller/           # REST API endpoints
│   │   │   ├── service/              # Business logic
│   │   │   ├── repository/           # Data access layer
│   │   │   ├── entity/               # JPA entities
│   │   │   ├── dtos/                 # Data transfer objects
│   │   │   ├── config/               # Spring configurations
│   │   │   ├── security/             # Security configs
│   │   │   ├── filter/               # JWT authentication filter
│   │   │   ├── advice/               # Global exception handling
│   │   │   ├── enums/                # Enumerations
│   │   │   └── specification/        # JPA specifications & Kafka consumers
│   │   └── resources/
│   │       ├── application.yaml      # Configuration
│   │       ├── static/               # Static resources
│   │       └── templates/            # Email templates
│   └── test/                         # Unit & integration tests
├── pom.xml                           # Maven configuration
├── Dockerfile                        # Docker image configuration
├── docker-compose-file.yml          # Multi-container setup
├── .env.example                      # Environment variables template
└── README.md                         # This file
```

### Key Packages

| Package | Purpose |
|---------|---------|
| `controller` | REST API endpoints for all entities |
| `service` | Business logic & transaction management |
| `repository` | Spring Data JPA & MongoDB repositories |
| `entity` | JPA entities and MongoDB documents |
| `dtos` | Request/Response DTOs |
| `config` | Spring configurations (Redis, Kafka, Mail) |
| `filter` | JWT authentication filter |
| `advice` | Global exception handling |
| `enums` | Role, OrderStatus, PaymentStatus, BookingStatus |
| `specification` | JPA criteria specifications & Kafka consumers |

---

## 📦 Prerequisites

Before you begin, ensure you have:

- **Java 21** or higher installed
- **Maven 3.9+** installed
- **Docker & Docker Compose** (for containerized setup)
- **Git** (for version control)
- **IDE**: IntelliJ IDEA, Eclipse, or VS Code with Java extensions

### System Requirements

- **CPU**: 4 cores minimum
- **RAM**: 8GB minimum
- **Disk**: 2GB free space
- **OS**: Windows 10+, macOS 10.14+, or Linux (Ubuntu 18.04+)

---

## 🚀 Installation & Setup

### Option 1: Using Docker Compose (Recommended)

This is the fastest way to get the entire stack running.

#### Step 1: Clone the Repository

```bash
git clone https://github.com/Ankit-rajput-08/flashsale.git
cd inventory-booking-service
```

#### Step 2: Create Environment File

```bash
cp example.env .env
```

Edit `.env` and set the required values:

```env
MYSQL_ROOT_PASSWORD=your_mysql_password
MYSQL_DATABASE=flashsale_db
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_app_password
JWT_SECRET_KEY=your_jwt_secret_key_min_32_chars
JWT_EXPIRATION=86400000
```

#### Step 3: Start All Services

```bash
docker-compose -f docker-compose-file.yml up -d
```

The application will be available at: `http://localhost:8085`

#### Step 4: Verify Services

```bash
docker-compose -f docker-compose-file.yml ps
```

All containers should show status `Up`.

---

### Option 2: Local Development Setup

#### Step 1: Clone the Repository

```bash
git clone https://github.com/Ankit-rajput-08/flashsale.git
cd inventory-booking-service
```

#### Step 2: Install Dependencies

```bash
mvn clean install
```

#### Step 3: Setup Databases

**MySQL:**
```bash
# Create database
mysql -u root -p -e "CREATE DATABASE flashsale_db;"
```

**Redis:**
- Install Redis from https://redis.io/download
- Start Redis: `redis-server`

**Kafka & Zookeeper:**
- Download from https://kafka.apache.org/download
- Start Zookeeper: `bin/zookeeper-server-start.sh config/zookeeper.properties`
- Start Kafka: `bin/kafka-server-start.sh config/server.properties`

#### Step 4: Configure Application

Create `src/main/resources/application-local.yaml`:

```yaml
server:
  port: 8085

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/flashsale_db
    username: root
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
  
  kafka:
    bootstrap-servers: localhost:9092
  
  mail:
    username: your_email@gmail.com
    password: your_app_password

jwt:
  secret: your_jwt_secret_key_min_32_chars
  expiration: 86400000
```

#### Step 5: Run the Application

```bash
mvn spring-boot:run
```

The application will start at: `http://localhost:8085`

---

## ⚙️ Configuration

### Environment Variables

| Variable | Description | Example |
|----------|-------------|---------|
| `SERVER_PORT` | Application port | `8085` |
| `DB_URL` | MySQL connection URL | `jdbc:mysql://localhost:3306/flashsale_db` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | `password123` |
| `REDIS_HOST` | Redis host | `localhost` |
| `REDIS_PORT` | Redis port | `6379` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers | `localhost:9092` |
| `MAIL_HOST` | SMTP host | `smtp.gmail.com` |
| `MAIL_PORT` | SMTP port | `587` |
| `MAIL_USERNAME` | Email address | `your_email@gmail.com` |
| `MAIL_PASSWORD` | Email app password | `app_password` |
| `JWT_SECRET_KEY` | JWT secret (min 32 chars) | `your_secret_key_here` |
| `JWT_EXPIRATION` | JWT expiration (ms) | `86400000` (24 hours) |

### Application Properties

Modify `src/main/resources/application.yaml`:

```yaml
server:
  port: 8085

spring:
  application:
    name: inventory-booking-service
  
  jpa:
    hibernate:
      ddl-auto: update  # Options: create, create-drop, update, validate
    show-sql: true      # Set to false in production
```

---

## ▶️ Running the Application

### Via Maven

```bash
mvn spring-boot:run
```

### Via JAR

```bash
mvn clean package
java -jar target/inventory-booking-service-0.0.1-SNAPSHOT.jar
```

### Via Docker

```bash
docker build -t inventory-booking-service:latest .
docker run -p 8085:8085 inventory-booking-service:latest
```

### Health Check

```bash
curl http://localhost:8085/actuator/health
```

---

## 📚 API Documentation

### Base URL
```
http://localhost:8085/api
```

### Authentication

All protected endpoints require JWT token in header:

```
Authorization: Bearer <jwt_token>
```

### Endpoints Overview

#### **Authentication**
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/register` | Register new user |
| POST | `/auth/login` | Login and get JWT token |
| POST | `/auth/refresh` | Refresh JWT token |

#### **Users**
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/users/{id}` | Get user by ID |
| PUT | `/users/{id}` | Update user profile |
| DELETE | `/users/{id}` | Delete user |

#### **Products**
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/products` | Get all products |
| GET | `/products/{id}` | Get product by ID |
| POST | `/products` | Create product (Admin) |
| PUT | `/products/{id}` | Update product (Admin) |
| DELETE | `/products/{id}` | Delete product (Admin) |

#### **Inventory**
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/inventory/{productId}` | Get inventory |
| PUT | `/inventory/{productId}` | Update stock |

#### **Bookings**
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/bookings` | Create booking |
| GET | `/bookings/{id}` | Get booking |
| PUT | `/bookings/{id}/confirm` | Confirm booking |
| DELETE | `/bookings/{id}` | Cancel booking |

#### **Orders**
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/orders` | Create order |
| GET | `/orders/{id}` | Get order |
| GET | `/orders/user/{userId}` | Get user orders |
| PUT | `/orders/{id}/status` | Update order status |

#### **Payments**
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/payments` | Process payment |
| GET | `/payments/{id}` | Get payment |
| GET | `/payments/order/{orderId}` | Get payment by order |

### Example Requests

**Register User:**
```bash
curl -X POST http://localhost:8085/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "Password@123",
    "name": "John Doe"
  }'
```

**Login:**
```bash
curl -X POST http://localhost:8085/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "Password@123"
  }'
```

**Get Products:**
```bash
curl -X GET http://localhost:8085/api/products \
  -H "Authorization: Bearer <your_jwt_token>"
```

---

## 🗄️ Database Schema

### MySQL Tables

#### `users`
- `id` (PK): User ID
- `email`: Email address (unique)
- `password`: Hashed password
- `name`: Full name
- `role`: User role (ADMIN, USER)
- `created_at`: Account creation date
- `updated_at`: Last update date

#### `products`
- `id` (PK): Product ID
- `name`: Product name
- `description`: Product description
- `price`: Product price
- `category`: Product category
- `image_url`: Product image
- `created_at`: Creation date

#### `inventory`
- `id` (PK): Inventory ID
- `product_id` (FK): Product reference
- `available_quantity`: Available stock
- `reserved_quantity`: Reserved stock
- `total_quantity`: Total stock

#### `bookings`
- `id` (PK): Booking ID
- `user_id` (FK): User reference
- `product_id` (FK): Product reference
- `quantity`: Booked quantity
- `status`: Booking status
- `expires_at`: Booking expiration

#### `orders`
- `id` (PK): Order ID
- `user_id` (FK): User reference
- `total_price`: Order total
- `status`: Order status
- `created_at`: Order date

#### `payments`
- `id` (PK): Payment ID
- `order_id` (FK): Order reference
- `amount`: Payment amount
- `method`: Payment method
- `status`: Payment status
- `transaction_id`: External transaction ID

### MongoDB Collections

#### `order_audit_logs`
- `_id`: Document ID
- `order_id`: Order reference
- `action`: Audit action
- `timestamp`: Action timestamp
- `details`: Audit details

#### `payment_logs`
- `_id`: Document ID
- `payment_id`: Payment reference
- `transaction_details`: Transaction info
- `timestamp`: Log timestamp

---

## 🧪 Testing

### Run Tests

```bash
# Unit tests
mvn test

# Integration tests
mvn verify

# With coverage
mvn jacoco:report
```

### Test Structure

```
src/test/java/
├── config/          # Test configurations
├── controller/      # Controller tests
├── service/         # Service tests
└── repository/      # Repository tests
```

---

## 🐛 Troubleshooting

### Common Issues

#### 1. Database Connection Failed
```
Check if MySQL is running:
mysql -u root -p -e "SELECT 1;"

Verify connection string in application.yaml
```

#### 2. Redis Connection Error
```
Verify Redis is running:
redis-cli ping

Should return: PONG
```

#### 3. Kafka Connection Issues
```
Check Zookeeper is running:
bin/zookeeper-shell.sh localhost:2181

Check Kafka is running:
bin/kafka-broker-api-versions.sh --bootstrap-server localhost:9092
```

#### 4. JWT Token Expired
```
Solution: Use refresh token endpoint to get new token
POST /api/auth/refresh
```

#### 5. Port Already in Use
```
Change port in application.yaml:
server:
  port: 8086

Or kill the process using the port:
# Linux/Mac:
lsof -i :8085 | grep LISTEN | awk '{print $2}' | xargs kill -9

# Windows:
netstat -ano | findstr :8085
taskkill /PID <PID> /F
```

---

## 📊 Performance Optimization

### Caching Strategy
- Product data cached in Redis for 1 hour
- User sessions cached in Redis
- Inventory checks use distributed locks

### Database Optimization
- Indexed queries on `user_id`, `product_id`, `order_id`
- Connection pooling configured
- Lazy loading for relations

### Kafka Configuration
- Consumer groups for order processing
- Batch processing for bulk operations

---

## 🔒 Security Best Practices

1. **JWT Secrets**: Use strong, random secret keys (min 32 characters)
2. **Password Hashing**: Passwords stored using BCrypt
3. **HTTPS**: Enable in production
4. **CORS**: Configure allowed origins
5. **Input Validation**: All inputs validated using Jakarta Validation
6. **SQL Injection Prevention**: Using JPA parameterized queries
7. **Rate Limiting**: Implement API rate limiting for production

---

## 📝 Contributing

### Development Workflow

1. Fork the repository
2. Create feature branch: `git checkout -b feature/feature-name`
3. Make changes and commit: `git commit -m "Add feature"`
4. Push to branch: `git push origin feature/feature-name`
5. Open Pull Request

### Code Standards

- Follow Google Java Style Guide
- Write unit tests for new features
- Update documentation
- Ensure all tests pass before PR

---

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 👥 Support

For issues, questions, or suggestions:

- **GitHub Issues**: [Create an Issue](https://github.com/Ankit-rajput-08/flashsale/issues)
- **Email**: support@flashsale.com
- **Documentation**: [Full Docs](https://github.com/Ankit-rajput-08/flashsale/wiki)

---

## 🎉 Acknowledgments

- Spring Boot community
- Apache Kafka documentation
- Redis documentation
- MySQL community

---

**Built with ❤️ by Ankit Rajput**

Last Updated: 2026-08-01
