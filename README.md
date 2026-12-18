# 🛒 SB-Ecom – Spring Boot E-Commerce REST API

A RESTful E-Commerce backend application built using **Java, Spring Boot, Spring Security, JWT, Spring Data JPA, and MySQL**.

The application provides a complete backend for an online store — product catalog management, category management, shopping cart operations, address management, order placement, and secure JWT-based authentication with role-based access control (User, Seller, Admin).

---

## 🚀 Features

### 1. Authentication & Authorization
- User signup and signin.
- JWT-based stateless authentication delivered via HTTP cookie.
- Custom JWT filter for validating tokens on every request.
- Role-based access control — `ROLE_USER`, `ROLE_SELLER`, `ROLE_ADMIN`.
- Signout with cookie invalidation.
- Fetch current authenticated username / user details.

### 2. Category Management
- Create product categories.
- Retrieve all categories with pagination and sorting.
- Update existing categories.
- Delete categories.

### 3. Product Management
- Add products under specific categories.
- Retrieve all products with pagination and sorting.
- Retrieve products by category.
- Search products using keywords.
- Update product information.
- Delete products.
- Upload and update product images.
- Automatic special price calculation based on discount percentage.

### 4. Cart Management
- Add products to the logged-in user's cart (auto-created on first use).
- Stock validation before adding/updating items.
- Update item quantity (increment/decrement) with automatic removal at zero quantity.
- Remove a product from the cart.
- View the logged-in user's cart or all carts (admin).
- Automatic cart total recalculation on every change.

### 5. Address Management
- Add, update, and delete delivery addresses.
- Retrieve all addresses or a specific address by ID.
- Retrieve all addresses belonging to the logged-in user.

### 6. Order Management
- Place an order from the current cart and a selected address.
- Snapshot of product price and discount at the time of purchase (order history stays accurate even if product prices change later).
- Automatic stock deduction on order placement.
- Automatic cart clearing after a successful order.
- Payment details captured per order (payment method, gateway name, payment ID, status).

### 7. Pagination and Sorting
- Retrieve records page by page.
- Configure page number and page size.
- Sort records using a specified field.
- Configure ascending or descending sort order.

### 8. Error Handling
- Centralized global exception handling (`@RestControllerAdvice`).
- Consistent error responses for validation errors, resource-not-found errors, business rule violations, and database constraint violations.

### 9. API Documentation
- OpenAPI integration.
- Swagger UI support for exploring and testing REST APIs.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 3.5.15 | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database persistence |
| Hibernate | ORM |
| MySQL | Relational database |
| Spring Security | Application security |
| JSON Web Token (JJWT) | Token-based authentication |
| ModelMapper | DTO and entity mapping |
| Lombok | Boilerplate code reduction |
| Jakarta Validation | Request validation |
| SpringDoc OpenAPI | API documentation |
| Maven | Dependency management and build |

---

## 🏗️ Project Architecture

The application follows a layered architecture to separate responsibilities and improve maintainability.

```text
Client (Postman / Frontend)
          |
          v
   Security Filter Chain (JWT)
          |
          v
     Controllers
          |
          v
       Services
          |
          v
     Repositories
          |
          v
      MySQL DB
```

### Main Layers

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| Service | Contains business logic |
| Repository | Performs database operations |
| Model | Represents database entities |
| Payload / DTO | Transfers data between client and application |
| Security | Handles authentication (JWT) and authorization |
| Config | Contains application configuration (e.g., ModelMapper bean, constants) |
| Exception | Handles application exceptions globally |

### Core Entities & Relationships

- **User** — has many `Role`s, one `Cart`, many `Address`es.
- **Category** — has many `Product`s.
- **Product** — belongs to a `Category`, appears in many `CartItem`s / `OrderItem`s.
- **Cart** — belongs to a `User`, has many `CartItem`s.
- **Order** — belongs to a `User` (by email), has an `Address`, a `Payment`, and many `OrderItem`s.
- **OrderItem** — an immutable snapshot of a product's price/discount at the time of purchase.

---

## 📁 Project Structure

```text
sb-ecom/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/ecommerce/project/
│   │   │       │
│   │   │       ├── config/           # App configuration & constants
│   │   │       ├── controller/       # REST controllers
│   │   │       ├── exception/        # Custom exceptions & global handler
│   │   │       ├── model/            # JPA entities
│   │   │       ├── payload/          # DTOs & request/response wrappers
│   │   │       ├── repository/       # Spring Data JPA repositories
│   │   │       ├── security/
│   │   │       │   ├── jwt/          # JWT utils & filter
│   │   │       │   ├── request/      # Login/Signup request models
│   │   │       │   ├── response/     # Auth response models
│   │   │       │   └── services/     # UserDetails implementations
│   │   │       ├── service/          # Business logic (interfaces + impls)
│   │   │       ├── util/             # Auth utility helpers
│   │   │       └── SbEcomApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── images/
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

## ⚙️ Getting Started

### Prerequisites

Make sure you have installed:

- Java JDK 17 or later
- Maven 3.8+
- MySQL 8+
- Git
- Postman (optional, for API testing)

### 1. Clone the Repository

```bash
git clone https://github.com/Pratik94229/sb-ecom.git
```

Navigate to the project directory:

```bash
cd sb-ecom
```

### 2. Create MySQL Database

Open MySQL and execute:

```sql
CREATE DATABASE ecom;
```

### 3. Configure Database Connection

Open:

`src/main/resources/application.properties`

Configure your MySQL connection and JWT settings:

```properties
spring.application.name=sb-ecom

spring.datasource.url=jdbc:mysql://localhost:3306/ecom
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

server.port=8080

project.image=images/

spring.app.jwtSecret=YOUR_BASE64_ENCODED_JWT_SECRET
spring.app.jwtExpirationMs=86400000
spring.ecom.app.jwtCookieName=springBootEcom
```

> ⚠️ **Security note:** Do not commit real credentials or secrets to GitHub. Use environment variables or a secrets manager (e.g., `${DB_PASSWORD}`, `${JWT_SECRET}`) for production deployments. Use a strong, unique, Base64-encoded JWT secret.

### 4. Build the Application

Using Maven:

```bash
mvn clean install
```

Or using the Maven wrapper:

```bash
./mvnw clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

Or:

```bash
./mvnw spring-boot:run
```

The application starts at:

`http://localhost:8080`

On startup, the app seeds default roles and three demo users: `user1` / `password1`, `seller1` / `password2`, and `admin` / `adminPass`.

---

## 🔗 REST API Endpoints

All endpoints use the `/api` base path.

### 🔐 Authentication APIs (`/api/auth`) — public

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Register a new user |
| POST | `/api/auth/signin` | Log in and receive a JWT cookie |
| POST | `/api/auth/signout` | Log out and clear the JWT cookie |
| GET | `/api/auth/username` | Get the current authenticated username |
| GET | `/api/auth/user` | Get the current authenticated user's details and roles |

**Example: Signup**

```http
POST /api/auth/signup
Content-Type: application/json
```

```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "role": ["seller"]
}
```

**Example: Signin**

```http
POST /api/auth/signin
Content-Type: application/json
```

```json
{
  "username": "john_doe",
  "password": "password123"
}
```

### 📂 Category APIs

| HTTP Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/public/categories` | Public | Get all categories (paginated) |
| POST | `/api/public/categories` | Public | Create a category |
| PUT | `/api/public/categories/{categoryId}` | Public | Update a category |
| DELETE | `/api/admin/{categoryId}` | Admin | Delete a category |

**Pagination and sorting example:**

```http
GET /api/public/categories?pageNumber=0&pageSize=10&sortBy=categoryId&sortOrder=asc
```

### 📦 Product APIs

| HTTP Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/admin/category/{categoryId}/product` | Admin | Add a product under a category |
| GET | `/api/public/products` | Public | Get all products (paginated) |
| GET | `/api/public/category/{categoryId}/products` | Public | Get products by category |
| GET | `/api/public/products/keyword/{keyword}` | Public | Search products by keyword |
| PUT | `/api/admin/product/{productId}` | Admin | Update a product |
| DELETE | `/api/admin/product/{productId}` | Admin | Delete a product |
| POST | `/api/products/{productId}/image` | Authenticated | Upload/update a product image |

**Example: Add a product**

```http
POST /api/admin/category/2/product
Content-Type: application/json
```

```json
{
  "productName": "Samsung Galaxy S24",
  "description": "Samsung smartphone",
  "quantity": 50,
  "price": 79999.00,
  "discount": 10.0
}
```

### 🛍️ Cart APIs — authenticated

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/cart/products/{productId}/quantity/{quantity}` | Add a product to the cart |
| GET | `/api/carts` | Get all carts (admin view) |
| GET | `/api/carts/users/cart` | Get the logged-in user's cart |
| PUT | `/api/cart/products/{productId}/quantity/{operation}` | Increase/decrease item quantity (`delete` to decrement, anything else to increment) |
| DELETE | `/api/carts/{cartId}/product/{productId}` | Remove a product from the cart |

### 🏠 Address APIs — authenticated

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/addresses` | Create a new address for the logged-in user |
| GET | `/api/addresses` | Get all addresses |
| GET | `/api/addresses/{addressId}` | Get a specific address |
| GET | `/api/users/addresses` | Get all addresses of the logged-in user |
| PUT | `/api/addresses/update` | Update the logged-in user's address |
| PUT | `/api/addresses/{addressId}` | Update a specific address by ID |
| DELETE | `/api/addresses/{addressId}` | Delete an address |

### 📑 Order APIs — authenticated

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/order/users/payments/{paymentMethod}` | Place an order using the current cart |

**Example: Place an order**

```http
POST /api/order/users/payments/card
Content-Type: application/json
```

```json
{
  "addressId": 1,
  "pgName": "Razorpay",
  "pgPaymentId": "pay_12345",
  "pgStatus": "success",
  "pgResponseMessage": "Payment successful"
}
```

---

## 📖 API Documentation – Swagger UI

Once the application is running, access the Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger UI allows you to:
- Explore available REST endpoints.
- View request and response structures.
- Execute API requests directly from the browser.
- Inspect HTTP status codes and responses.

---

## 🧪 API Testing

You can test the REST APIs using:

- Postman
- Swagger UI

Most endpoints are protected by Spring Security. Sign in via `/api/auth/signin` first — the JWT cookie returned in the response will be used automatically for subsequent authenticated requests in the same client session (Postman handles cookies automatically when cookie jar is enabled).

---

## 🎯 Learning Objectives

This project demonstrates practical implementation of:

- Building RESTful APIs using Spring Boot.
- Implementing layered application architecture.
- JWT-based stateless authentication with cookies.
- Role-based access control with Spring Security.
- Database integration using Spring Data JPA and Hibernate.
- Entity relationships and transactional database operations.
- DTO-based request and response handling with ModelMapper.
- Pagination and sorting.
- Cart and order consistency (price snapshotting, stock management).
- File upload handling using MultipartFile.
- Centralized exception handling.
- API documentation using OpenAPI and Swagger.

---

## 🔮 Possible Improvements

- Add optimistic/pessimistic locking on product stock to prevent overselling during concurrent checkouts.
- Externalize secrets (JWT secret, DB credentials) via environment variables or a secrets manager.
- Enable CSRF protection and use HttpOnly cookies for the JWT.
- Integrate a real payment gateway instead of mock payment fields.
- Add unit and integration test coverage for service-layer business logic.
- Introduce database migrations (Flyway/Liquibase) instead of `ddl-auto=update`.

---

## 👨‍💻 Author

**Pratik Thorat**

GitHub: [Pratik94229](https://github.com/Pratik94229)

Project Repository: [SB-Ecom](https://github.com/Pratik94229/sb-ecom)

---

⭐ If you find this project useful, consider giving it a star!
