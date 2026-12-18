# 🛒 SB-Ecom – Spring Boot E-Commerce REST API

A RESTful E-Commerce backend application built using **Java, Spring Boot, Spring Security, JWT, Spring Data JPA, and MySQL**.

The application provides APIs for managing product categories and products, including pagination, sorting, searching, and product image uploads. It also includes JWT-based authentication and security infrastructure for protecting application endpoints.

## 🚀 Features

### 1. Category Management
- Create product categories.
- Retrieve all categories.
- Retrieve categories with pagination.
- Sort categories by different fields.
- Update existing categories.
- Delete categories.

### 2. Product Management
- Add products under specific categories.
- Retrieve all products.
- Retrieve products by category.
- Search products using keywords.
- Update product information.
- Delete products.
- Upload and update product images.

### 3. Pagination and Sorting
- Retrieve records page by page.
- Configure page number and page size.
- Sort records using a specified field.
- Configure ascending or descending sorting.

### 4. Security
- Spring Security integration.
- JWT-based authentication infrastructure.
- Authentication entry point for handling unauthorized requests.
- Configurable JWT expiration.
- Secure API endpoint configuration.

### 5. API Documentation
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
| Security | Handles authentication and authorization |
| Config | Contains application configuration |
| Exception | Handles application exceptions |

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
│   │   │       ├── config/
│   │   │       │
│   │   │       ├── controller/
│   │   │       │   ├── CategoryController.java
│   │   │       │   └── ProductController.java
│   │   │       │
│   │   │       ├── exception/
│   │   │       │
│   │   │       ├── model/
│   │   │       │
│   │   │       ├── payload/
│   │   │       │
│   │   │       ├── repository/
│   │   │       │
│   │   │       ├── security/
│   │   │       │   └── jwt/
│   │   │       │
│   │   │       ├── service/
│   │   │       │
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

Configure your MySQL connection:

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
```

Configure a strong, unique JWT secret and appropriate expiration settings separately. Do not commit credentials or secrets to GitHub.

### 4. Build the Application

Using Maven:

```bash
mvn clean install
```

Alternatively, use the Maven wrapper:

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

The application will start at:

`http://localhost:8080`

---

## 🔗 REST API Endpoints

All endpoints use the `/api` base path.

### Category APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/public/categories` | Get all categories |
| POST | `/api/public/categories` | Create category |
| PUT | `/api/public/categories/{categoryId}` | Update category |
| DELETE | `/api/admin/{categoryId}` | Delete category |

**Pagination and sorting example:**

```http
GET /api/public/categories?pageNumber=0&pageSize=10&sortBy=categoryId&sortOrder=asc
```

### Product APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/admin/category/{categoryId}/product` | Add product |
| GET | `/api/public/products` | Get all products |
| GET | `/api/public/category/{categoryId}/products` | Get products by category |
| GET | `/api/public/products/keyword/{keyword}` | Search products by keyword |
| PUT | `/api/admin/product/{productId}` | Update product |
| DELETE | `/api/admin/product/{productId}` | Delete product |
| POST | `/api/products/{productId}/image` | Upload/update product image |

**Example: Get all products**

```http
GET /api/public/products?pageNumber=0&pageSize=10
```

**Example: Get products by category**

```http
GET /api/public/category/2/products
```

**Example: Search products**

```http
GET /api/public/products/keyword/mobile
```

**Example: Add a product**

```http
POST /api/admin/category/2/product
Content-Type: application/json
```

Request body:

```json
{
  "productName": "Samsung Galaxy S24",
  "image": "default.png",
  "description": "Samsung smartphone",
  "quantity": 50,
  "price": 79999.00,
  "discount": 10.0,
  "specialPrice": 71999.10
}
```

**Example: Upload product image**

```http
POST /api/products/1/image
Content-Type: multipart/form-data
```

Form-data:

| Key | Type | Value |
|---|---|---|
| image | File | Select an image |

---

## 📖 API Documentation – Swagger UI

Once the application is running, access the Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger UI allows you to:
- Explore available REST endpoints.
- View request and response structures.
- Execute API requests.
- Inspect HTTP status codes and responses.

---

## 🧪 API Testing

You can test the REST APIs using:

- Postman
- Swagger UI

For endpoints protected by Spring Security, provide the required authentication credentials or JWT token.

---

## 🎯 Learning Objectives

This project demonstrates practical implementation of:

- Building RESTful APIs using Spring Boot.
- Implementing layered application architecture.
- Database integration using Spring Data JPA and Hibernate.
- Entity relationships and database operations.
- DTO-based request and response handling.
- Pagination and sorting.
- Product and category CRUD operations.
- File upload handling using MultipartFile.
- Spring Security and JWT authentication.
- API documentation using OpenAPI and Swagger.

---

## 👨‍💻 Author

**Pratik Thorat**

GitHub: [Pratik94229](https://github.com/Pratik94229)

Project Repository: [SB-Ecom](https://github.com/Pratik94229/sb-ecom)

---

⭐ If you find this project useful, consider giving it a star!
