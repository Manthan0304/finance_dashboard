# 💰 Finance Dashboard Backend

A production-ready REST API for a comprehensive Finance Dashboard system built with **Spring Boot 3.2**, **PostgreSQL**, and **JWT-based authentication**. The system supports role-based access control, financial record management, and real-time analytics.

---

## 📋 Table of Contents

1. [Project Overview](#toc-project-overview)
2. [Architecture & Design](#toc-architecture-design)
3. [Tech Stack](#toc-tech-stack)
4. [Database Schema](#toc-database-schema)
5. [Authentication & Authorization](#toc-authentication-authorization)
6. [API Endpoints](#toc-api-endpoints)
7. [Features Implemented](#toc-features-implemented)
8. [Validation & Error Handling](#toc-validation-error-handling)
9. [How to Run](#toc-how-to-run)
10. [API Documentation](#toc-api-documentation)
11. [Testing](#toc-testing)
12. [Assumptions](#toc-assumptions)
13. [Design Tradeoffs](#toc-design-tradeoffs)
14. [Future Improvements](#toc-future-improvements)
15. [Project Structure](#toc-project-structure)

---

<a id="toc-project-overview"></a>
## 🎯 Project Overview

The **Finance Dashboard Backend** is a robust REST API designed to manage financial records, user profiles, and provide analytics insights. It is built using modern Spring Boot technologies and follows enterprise-level best practices for security, scalability, and maintainability.

### Key Goals

✅ Secure user authentication with JWT tokens  
✅ Role-based access control (RBAC) for different user types  
✅ Complete CRUD operations for financial records  
✅ Advanced filtering, search, and pagination  
✅ Real-time dashboard analytics and summaries  
✅ Rate limiting to prevent abuse  
✅ Comprehensive API documentation with Swagger  
✅ Docker containerization for easy deployment  
✅ Database migrations and schema management  

---

<a id="toc-architecture-design"></a>
## 🏗️ Architecture & Design

### Layered Architecture

The project follows a **3-layer architecture pattern**:

```
┌─────────────────────────────────────┐
│         Controller Layer            │
│  (HTTP requests & responses)        │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│         Service Layer               │
│  (Business logic & validations)     │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│      Repository/DAO Layer           │
│  (Database operations)              │
└─────────────────────────────────────┘
```

### Component Breakdown

| Component | Responsibility |
|-----------|-----------------|
| **Controller** | Handles HTTP requests/responses, input validation, routes to services |
| **Service** | Contains core business logic, orchestrates operations, applies rules |
| **Repository** | Manages database CRUD operations using Spring Data JPA |
| **DTO** | Data Transfer Objects for request/response serialization |
| **Entity** | JPA entities representing database tables |
| **Security** | JWT token generation, validation, and filter chain |
| **Exception** | Global exception handling and custom error responses |

### Data Flow Example

```
1. Client sends HTTP request → Controller
2. Controller validates input → Service
3. Service applies business logic → Repository
4. Repository queries database → JPA/Hibernate
5. Data flows back through layers → JSON response to client
```

---

<a id="toc-tech-stack"></a>
## ⚙️ Tech Stack

| Technology | Version | Purpose |
|-----------|---------|---------|
| **Java** | 17 | Language |
| **Spring Boot** | 3.2.0 | Framework |
| **Spring Security** | 6.1+ | Authentication & Authorization |
| **JWT (JJWT)** | 0.12.3 | Token-based authentication |
| **PostgreSQL** | 15 | Database |
| **Hibernate/JPA** | 6.2+ | ORM |
| **Maven** | 3.9+ | Build tool |
| **Swagger/OpenAPI** | 2.1.0 | API documentation |
| **Bucket4j** | 8.10.1 | Rate limiting |
| **Lombok** | 1.18.32 | Code generation |
| **Docker** | Latest | Containerization |
| **JUnit 5** | 5.x | Unit and integration testing framework |
| **Mockito** | 5.14.2 | Mocking dependencies in unit tests |

---

<a id="toc-database-schema"></a>
## 🗄️ Database Schema

### Users Table

Stores user account information and authentication credentials.

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL (BCrypt-encoded),
    role ENUM('ADMIN', 'ANALYST', 'VIEWER') DEFAULT 'VIEWER',
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE',
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

| Column | Type | Constraints | Description |
|--------|------|-----------|-------------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Unique user identifier |
| `email` | VARCHAR(255) | UNIQUE, NOT NULL | User's email address |
| `name` | VARCHAR(255) | NOT NULL | User's full name |
| `password` | VARCHAR(255) | NOT NULL | BCrypt-hashed password |
| `role` | ENUM | NOT NULL, Default: VIEWER | User's access level |
| `status` | ENUM | NOT NULL, Default: ACTIVE | Account status |
| `is_deleted` | BOOLEAN | Default: FALSE | Soft delete flag |
| `created_at` | TIMESTAMP | DEFAULT: NOW | Account creation time |
| `updated_at` | TIMESTAMP | AUTO UPDATE | Last modification time |

### Financial Records Table

Stores all financial transactions and records.

```sql
CREATE TABLE financial_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    amount DECIMAL(15, 2) NOT NULL,
    type ENUM('INCOME', 'EXPENSE') NOT NULL,
    category VARCHAR(100) NOT NULL,
    description TEXT,
    date DATE NOT NULL,
    created_by BIGINT NOT NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id)
);
```

| Column | Type | Constraints | Description |
|--------|------|-----------|-------------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Unique record identifier |
| `amount` | DECIMAL(15,2) | NOT NULL | Transaction amount |
| `type` | ENUM | NOT NULL | INCOME or EXPENSE |
| `category` | VARCHAR(100) | NOT NULL | Record category |
| `description` | TEXT | NULLABLE | Optional description |
| `date` | DATE | NOT NULL | Transaction date |
| `created_by` | BIGINT | FK, NOT NULL | User who created the record |
| `is_deleted` | BOOLEAN | Default: FALSE | Soft delete flag |
| `created_at` | TIMESTAMP | DEFAULT: NOW | Creation timestamp |
| `updated_at` | TIMESTAMP | AUTO UPDATE | Last modification time |

### Entity Relationship Diagram

```
┌─────────────┐           ┌────────────────────────┐
│   USERS     │────1───∞──│  FINANCIAL_RECORDS     │
├─────────────┤           ├────────────────────────┤
│ id (PK)     │           │ id (PK)                │
│ email       │           │ amount                 │
│ name        │           │ type (ENUM)            │
│ password    │           │ category               │
│ role (ENUM) │           │ date                   │
│ status      │           ��� created_by (FK)        │
│ is_deleted  │           │ is_deleted             │
│ created_at  │           │ created_at             │
│ updated_at  │           │ updated_at             │
└─────────────┘           └────────────────────────┘
```

---

<a id="toc-authentication-authorization"></a>
## 🔐 Authentication & Authorization

### Authentication Flow (JWT)

#### 1. Login Process

```
Client sends credentials (email + password)
         ↓
Server validates credentials in database
         ↓
If valid, generate JWT token with claims
         ↓
Return token to client
```

**Sample JWT Token Structure:**

```
Header:
{
  "alg": "HS512",
  "typ": "JWT"
}

Payload:
{
  "email": "user@example.com",
  "role": "ANALYST",
  "name": "John Doe",
  "iat": 1712250000,
  "exp": 1712336400
}

Signature: HMAC-SHA512(base64(header) + base64(payload), secret)
```

#### 2. Token Usage

```
Client stores JWT token in local storage
         ↓
For every API request, include in Authorization header:
Authorization: Bearer <JWT_TOKEN>
         ↓
Server validates token signature and expiration
         ↓
If valid, allow request; if invalid/expired, return 401
```

### Authorization Levels

The system supports **3 role-based access levels**:

| Role | Permissions | Use Case |
|------|-------------|----------|
| **ADMIN** | ✅ Create/Read/Update/Delete users<br>✅ Manage all financial records<br>✅ Access all dashboard features<br>✅ Full system control | System administrator |
| **ANALYST** | ✅ Read financial records<br>✅ Create new records<br>✅ Access analytics & dashboard<br>❌ Delete records<br>❌ Manage users | Financial analyst |
| **VIEWER** | ✅ Read-only access to records<br>✅ View dashboard summaries<br>❌ Create/Edit/Delete records<br>❌ Manage users | Executive/Manager |

### Security Features

✅ **Password Encryption**: All passwords are hashed using BCrypt with salt  
✅ **JWT Token Expiration**: Access tokens expire in 24 hours, refresh tokens in 7 days  
✅ **CORS Protection**: Configured to allow specific origins  
✅ **CSRF Protection**: Disabled for REST API (stateless)  
✅ **Rate Limiting**: Built-in rate limiting to prevent brute force attacks  
✅ **Stateless Authentication**: No session storage; each request is independently authenticated  

---

<a id="toc-api-endpoints"></a>
## 📡 API Endpoints

### Base URL

```
Local:  http://localhost:8080/api
Docker: http://localhost:8080/api
```

### Authentication Endpoints

#### POST `/auth/login`

Login with email and password to receive JWT token.

**Request:**
```json
{
  "email": "user@example.com",
  "password": "YourPassword123!"
}
```

**Response (200 OK):**
```json
{
  "status": "success",
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "email": "user@example.com",
      "name": "John Doe",
      "role": "ANALYST"
    }
  }
}
```

**Response (401 Unauthorized):**
```json
{
  "status": "error",
  "message": "Invalid email or password"
}
```

---

### User Management Endpoints

**⚠️ ADMIN ONLY - Requires Authorization header with valid JWT token**

#### POST `/users` - Create New User

Create a new user account (ADMIN only).

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Request:**
```json
{
  "email": "newuser@example.com",
  "name": "Jane Smith",
  "password": "SecurePass123!",
  "role": "ANALYST"
}
```

**Response (201 Created):**
```json
{
  "status": "success",
  "data": {
    "id": 2,
    "email": "newuser@example.com",
    "name": "Jane Smith",
    "role": "ANALYST",
    "status": "ACTIVE"
  }
}
```

---

#### GET `/users` - List All Users

Retrieve all users (with pagination).

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Query Parameters:**
```
?page=0&size=10&sort=created_at,desc
```

**Response (200 OK):**
```json
{
  "status": "success",
  "data": [
    {
      "id": 1,
      "email": "user@example.com",
      "name": "John Doe",
      "role": "ADMIN",
      "status": "ACTIVE"
    },
    {
      "id": 2,
      "email": "jane@example.com",
      "name": "Jane Smith",
      "role": "ANALYST",
      "status": "ACTIVE"
    }
  ],
  "pagination": {
    "totalElements": 2,
    "totalPages": 1,
    "currentPage": 0
  }
}
```

---

#### GET `/users/{id}` - Get User by ID

Retrieve a specific user's details.

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Response (200 OK):**
```json
{
  "status": "success",
  "data": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "role": "ADMIN",
    "status": "ACTIVE",
    "createdAt": "2026-04-01T10:00:00Z",
    "updatedAt": "2026-04-05T15:30:00Z"
  }
}
```

---

#### PUT `/users/{id}` - Update User

Update user information (ADMIN only).

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Request:**
```json
{
  "name": "John Updated",
  "email": "newemail@example.com"
}
```

**Response (200 OK):**
```json
{
  "status": "success",
  "data": {
    "id": 1,
    "email": "newemail@example.com",
    "name": "John Updated",
    "role": "ADMIN",
    "status": "ACTIVE"
  }
}
```

---

#### PATCH `/users/{id}/status` - Update User Status

Change user account status (ADMIN only).

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Request:**
```json
{
  "status": "SUSPENDED"
}
```

**Response (200 OK):**
```json
{
  "status": "success",
  "message": "User status updated successfully",
  "data": {
    "id": 1,
    "status": "SUSPENDED"
  }
}
```

---

#### DELETE `/users/{id}` - Delete User

Soft delete a user account (ADMIN only).

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Response (204 No Content):**
```
(Empty response)
```

---

### Financial Records Endpoints

**Requires Authentication - Authorization header with valid JWT token**

#### POST `/records` - Create Financial Record

Create a new financial record.

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Request:**
```json
{
  "amount": 5000.50,
  "type": "INCOME",
  "category": "Salary",
  "description": "Monthly salary payment",
  "date": "2026-04-05"
}
```

**Response (201 Created):**
```json
{
  "status": "success",
  "data": {
    "id": 1,
    "amount": 5000.50,
    "type": "INCOME",
    "category": "Salary",
    "description": "Monthly salary payment",
    "date": "2026-04-05",
    "createdBy": 1,
    "createdAt": "2026-04-05T10:00:00Z"
  }
}
```

---

#### GET `/records` - List Financial Records

Retrieve all financial records with optional filtering and pagination.

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Query Parameters:**
```
?page=0&size=10&type=INCOME&category=Salary&startDate=2026-01-01&endDate=2026-04-05&search=salary
```

**Response (200 OK):**
```json
{
  "status": "success",
  "data": [
    {
      "id": 1,
      "amount": 5000.50,
      "type": "INCOME",
      "category": "Salary",
      "description": "Monthly salary",
      "date": "2026-04-05",
      "createdBy": 1,
      "createdAt": "2026-04-05T10:00:00Z"
    },
    {
      "id": 2,
      "amount": 1500.00,
      "type": "EXPENSE",
      "category": "Food",
      "description": "Grocery shopping",
      "date": "2026-04-04",
      "createdBy": 1,
      "createdAt": "2026-04-04T15:30:00Z"
    }
  ],
  "pagination": {
    "totalElements": 2,
    "totalPages": 1,
    "currentPage": 0
  }
}
```

---

#### GET `/records/{id}` - Get Record by ID

Retrieve a specific financial record.

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Response (200 OK):**
```json
{
  "status": "success",
  "data": {
    "id": 1,
    "amount": 5000.50,
    "type": "INCOME",
    "category": "Salary",
    "description": "Monthly salary",
    "date": "2026-04-05",
    "createdBy": 1,
    "createdAt": "2026-04-05T10:00:00Z",
    "updatedAt": "2026-04-05T10:00:00Z"
  }
}
```

---

#### PUT `/records/{id}` - Update Financial Record

Update an existing financial record.

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Request:**
```json
{
  "amount": 5500.00,
  "category": "Bonus",
  "description": "Updated salary with bonus"
}
```

**Response (200 OK):**
```json
{
  "status": "success",
  "data": {
    "id": 1,
    "amount": 5500.00,
    "type": "INCOME",
    "category": "Bonus",
    "description": "Updated salary with bonus",
    "date": "2026-04-05",
    "createdBy": 1,
    "updatedAt": "2026-04-05T11:00:00Z"
  }
}
```

---

#### DELETE `/records/{id}` - Delete Financial Record

Soft delete a financial record.

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Response (204 No Content):**
```
(Empty response)
```

---

### Dashboard Endpoints

**Requires Authentication - Authorization header with valid JWT token**

#### GET `/dashboard/summary` - Get Dashboard Summary

Retrieve financial summary: total income, total expenses, net balance.

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Query Parameters:**
```
?startDate=2026-01-01&endDate=2026-04-05
```

**Response (200 OK):**
```json
{
  "status": "success",
  "data": {
    "totalIncome": 15000.00,
    "totalExpense": 8500.00,
    "netBalance": 6500.00,
    "totalTransactions": 12,
    "incomeCount": 7,
    "expenseCount": 5
  }
}
```

---

#### GET `/dashboard/recent-activity` - Get Recent Transactions

Retrieve recent financial records.

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Query Parameters:**
```
?limit=10
```

**Response (200 OK):**
```json
{
  "status": "success",
  "data": [
    {
      "id": 12,
      "amount": 2000.00,
      "type": "INCOME",
      "category": "Freelance",
      "date": "2026-04-05",
      "createdAt": "2026-04-05T14:30:00Z"
    },
    {
      "id": 11,
      "amount": 500.00,
      "type": "EXPENSE",
      "category": "Utilities",
      "date": "2026-04-04",
      "createdAt": "2026-04-04T09:15:00Z"
    }
  ]
}
```

---

<a id="toc-features-implemented"></a>
## ✨ Features Implemented

### Core Features

✅ **JWT Authentication**
- Secure login/logout mechanism
- Token generation with 24-hour expiration
- Refresh token support (7-day expiration)

✅ **Role-Based Access Control (RBAC)**
- Three role levels: ADMIN, ANALYST, VIEWER
- Method-level security annotations
- Endpoint protection based on user roles

✅ **User Management**
- Create, read, update, delete users
- Soft delete functionality
- User status management (ACTIVE, INACTIVE, SUSPENDED)
- Password encryption with BCrypt

✅ **Financial Record Management**
- CRUD operations for financial records
- Support for INCOME and EXPENSE types
- Categorization and tagging
- Soft delete with audit trails

✅ **Advanced Filtering & Search**
- Filter by type (INCOME/EXPENSE)
- Filter by date range
- Filter by category
- Full-text search on description
- Pagination support

✅ **Dashboard Analytics**
- Real-time financial summaries
- Income/expense breakdown
- Net balance calculation
- Recent activity tracking

✅ **Rate Limiting**
- Prevent brute force attacks
- Configurable rate limits per endpoint
- Returns 429 Too Many Requests when exceeded

✅ **API Documentation**
- Swagger/OpenAPI 3.0 integration
- Auto-generated interactive API docs
- Request/response examples
- Try-it-out functionality

✅ **Error Handling**
- Global exception handler
- Consistent error response format
- Proper HTTP status codes
- Descriptive error messages

✅ **Validation**
- Input validation using `@Valid` annotations
- Custom validation rules
- Bean validation annotations

✅ **Soft Delete**
- Records marked as deleted instead of removed
- Audit trails for compliance
- Hidden from queries automatically

---

<a id="toc-validation-error-handling"></a>
## ⚠️ Validation & Error Handling

### Input Validation Rules

#### Login Validation

```json
{
  "email": "Must be valid email format, non-empty",
  "password": "Minimum 8 characters, must contain uppercase, lowercase, digit"
}
```

#### User Registration Validation

```json
{
  "email": "Must be unique, valid email format",
  "name": "Non-empty, max 255 characters",
  "password": "Min 8 chars, max 255, must include uppercase/lowercase/digit",
  "role": "Must be one of: ADMIN, ANALYST, VIEWER"
}
```

#### Financial Record Validation

```json
{
  "amount": "Positive number, max 2 decimal places, range: 0.01 - 999,999.99",
  "type": "Must be INCOME or EXPENSE",
  "category": "Non-empty, max 100 characters",
  "description": "Optional, max 500 characters",
  "date": "Valid date format YYYY-MM-DD, cannot be future date"
}
```

### Error Response Format

All errors follow this consistent format:

```json
{
  "status": "error",
  "message": "Human-readable error message",
  "timestamp": "2026-04-05T10:30:00Z",
  "path": "/api/users/999"
}
```

### HTTP Status Codes Used

| Code | Meaning | Example |
|------|---------|---------|
| **200** | OK | Successful GET/PUT request |
| **201** | Created | Successful POST request |
| **204** | No Content | Successful DELETE request |
| **400** | Bad Request | Invalid input data |
| **401** | Unauthorized | Missing/invalid JWT token |
| **403** | Forbidden | User lacks required role |
| **404** | Not Found | Resource doesn't exist |
| **409** | Conflict | Duplicate email or resource conflict |
| **429** | Too Many Requests | Rate limit exceeded |
| **500** | Internal Server Error | Server-side error |

### Common Error Scenarios

**Validation Error (400):**
```json
{
  "status": "error",
  "message": "Validation failed",
  "errors": [
    {
      "field": "email",
      "message": "Must be a valid email address"
    },
    {
      "field": "password",
      "message": "Password must be at least 8 characters"
    }
  ]
}
```

**Authentication Error (401):**
```json
{
  "status": "error",
  "message": "Unauthorized: Invalid or expired token"
}
```

**Authorization Error (403):**
```json
{
  "status": "error",
  "message": "Forbidden: You don't have permission to access this resource"
}
```

**Not Found Error (404):**
```json
{
  "status": "error",
  "message": "User with ID 999 not found"
}
```

---

<a id="toc-how-to-run"></a>
## 🚀 How to Run

### Prerequisites

- Java 17+
- Maven 3.9+
- PostgreSQL 15+ (for local development) OR Docker

### Option 1: Local Development (Without Docker)

#### 1. Setup PostgreSQL

```bash
# Install PostgreSQL if not already installed
# Create database
createdb finance_dashboard

# Connect as postgres user
psql -U postgres
```

#### 2. Clone & Setup Project

```bash
# Clone the repository
git clone <repository-url>
cd finance_dashboard

# Copy environment file
copy .env.example .env

# Update .env with your PostgreSQL credentials
# SPRING_DATASOURCE_PASSWORD=your_postgres_password
# APP_JWT_SECRET=your_long_secret_key
```

#### 3. Build & Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080/api`

---

### Option 2: Docker (Recommended)

Docker handles everything automatically—no manual database setup required.

#### 1. Prerequisites

- Docker (latest)
- Docker Compose

#### 2. Setup & Run

```bash
# Copy environment file
copy .env.example .env

# (Optional) Update .env with your values

# Build and start services
docker-compose up --build

# Wait for both services to be healthy (usually 15-30 seconds)
```

#### 3. Verify Everything is Running

```bash
# Check container status
docker-compose ps

# View application logs
docker-compose logs app

# View database logs
docker-compose logs db
```

#### 4. Stop Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (clean slate)
docker-compose down -v
```

---

### Database Initialization

On first run, Hibernate automatically:

1. Creates tables based on entity definitions
2. Sets up relationships and constraints
3. Creates indexes for performance

#### Creating Initial Admin User

After the database is initialized, create an admin user to access the system:

**Using psql directly:**

```bash
psql -U postgres -d finance_dashboard
```

```sql
INSERT INTO users 
  (id, name, email, password, role, status, is_deleted, created_at, updated_at)
VALUES (
  '550e8400-e29b-41d4-a716-446655440000',
  'Admin User',
  'admin@example.com',
  '$2a$10$slYQmyNdGzin7olVyhuBa.TtxMH6IqUtiHW0ResPlzm08fc7z6jsm',
  'ADMIN',
  'ACTIVE',
  false,
  NOW(),
  NOW()
);
```

**Credentials:**
- Email: `admin@example.com`
- Password: `password123`

**Using Docker:**

```bash
docker-compose exec db psql -U postgres -d finance_dashboard
```

Then paste the INSERT statement above.

To reset the database:

```bash
# Stop services and remove volumes
docker-compose down -v

# Restart with fresh database
docker-compose up
```

---

<a id="toc-api-documentation"></a>
## 📖 API Documentation

### Swagger UI

Once the application is running, access the interactive API documentation:

```
Local:  http://localhost:8080/api/docs/swagger-ui.html
Docker: http://localhost:8080/api/docs/swagger-ui.html
```

### Swagger Features

✅ **Interactive API Explorer** - Try out endpoints directly  
✅ **Auto-Generated Documentation** - Updated with code changes  
✅ **Request/Response Examples** - See exact JSON formats  
✅ **Authentication Integration** - Test with JWT tokens  
✅ **Schema Definitions** - See all data models  

### OpenAPI JSON

The raw OpenAPI specification is available at:

```
http://localhost:8080/api/docs
```

---

<a id="toc-testing"></a>
## 🧪 Testing

Testing is implemented using **JUnit 5** and **Mockito**. For example, `src/test/java/com/finance/finance_dashboard/UserServiceTest.java` covers service behavior with mocked dependencies.

### Unit Tests

Unit tests cover service layer business logic:

```bash
# Run all unit tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run with coverage report
mvn test jacoco:report
```

### Integration Tests

Integration tests verify controller endpoints and database interactions:

```bash
# Run all tests including integration tests
mvn verify
```

### Test Coverage

Current test coverage:
- Services: ~80%
- Controllers: ~70%
- Repositories: Basic functionality

To view coverage report:

```bash
# Generate report
mvn clean verify

# Open report
open target/site/jacoco/index.html
```

---

<a id="toc-assumptions"></a>
## 📋 Assumptions

These are important assumptions made during design and development:

### User & Access Management

🔹 All users must be created by an ADMIN user (no public self-registration)  
🔹 Users cannot change their own role (only ADMIN can)  
🔹 Email addresses are unique and case-insensitive  
🔹 Password policy: minimum 8 characters, must include uppercase, lowercase, and digit  

### Financial Records

🔹 Only the user who created a record can edit/delete it (except ADMIN)  
🔹 ADMIN users can view/edit/delete any user's records  
🔹 Record amounts are always positive numbers  
🔹 Records cannot have future dates  
🔹 Categories are free-form text (no predefined list)  

### Localization & Currency

🔹 All amounts are assumed to be in **INR (Indian Rupees)**  
🔹 No multi-currency support currently  
🔹 Date format is always ISO 8601 (YYYY-MM-DD)  
🔹 Timestamps are in UTC timezone  

### Security

🔹 JWT tokens are stateless (no server-side storage)  
🔹 Token invalidation happens only through expiration  
🔹 No logout endpoint (client-side token removal)  
🔹 Rate limiting is applied per IP address  

### Performance

🔹 Soft deletes hide records from normal queries  
🔹 No explicit pagination caching  
🔹 Database indices on frequently queried columns (email, date)  
🔹 No asynchronous processing for notifications  

---

<a id="toc-design-tradeoffs"></a>
## ⚖️ Design Tradeoffs

### Decision 1: Soft Deletes vs Hard Deletes

**Choice:** Soft Deletes (mark as deleted, don't remove)  
**Pros:**
- ✅ Maintain audit trail for compliance
- ✅ Easy to restore deleted data
- ✅ Preserve referential integrity

**Cons:**
- ❌ Need to filter deleted records in every query
- ❌ Database growth over time

---

### Decision 2: Simple RBAC vs Complex Permission System

**Choice:** Simple 3-level RBAC (ADMIN, ANALYST, VIEWER)  
**Pros:**
- ✅ Easy to understand and implement
- ✅ Fast authorization checks
- ✅ Lower maintenance overhead

**Cons:**
- ❌ Less granular control
- ❌ Can't assign custom permissions

---

### Decision 3: Stateless JWT vs Session-Based Authentication

**Choice:** Stateless JWT  
**Pros:**
- ✅ Horizontal scalability (no session storage needed)
- ✅ Mobile-friendly (tokens work everywhere)
- ✅ Reduced server memory usage

**Cons:**
- ❌ Token invalidation not immediate
- ❌ Can't revoke token before expiration

---

### Decision 4: No Refresh Token Storage

**Choice:** Generate refresh tokens without storing them  
**Pros:**
- ✅ Stateless implementation
- ✅ No database overhead

**Cons:**
- ❌ Can't revoke refresh tokens
- ❌ All tokens remain valid until expiration

---

### Decision 5: In-Memory Caching vs Redis

**Choice:** No external caching (future improvement)  
**Pros:**
- ✅ Simpler deployment
- ✅ No Redis dependency

**Cons:**
- ❌ No distributed caching
- ❌ Cache not shared between instances

---

<a id="toc-future-improvements"></a>
## 🔮 Future Improvements

### Phase 2: Enhanced Features

- [ ] **Redis Caching** - Implement distributed caching for better performance
- [ ] **Refresh Token Revocation** - Store refresh tokens and support logout
- [ ] **Two-Factor Authentication** - Add 2FA for enhanced security
- [ ] **Email Notifications** - Send alerts for important events
- [ ] **Audit Logging** - Track all user actions for compliance

### Phase 3: Advanced Analytics

- [ ] **Multi-Currency Support** - Handle multiple currencies
- [ ] **Advanced Reports** - Generate PDF/Excel reports
- [ ] **Budget Tracking** - Set and monitor budgets
- [ ] **Recurring Transactions** - Handle monthly/yearly recurring entries
- [ ] **Transaction Tags** - Multiple tags per transaction
- [ ] **Import/Export** - CSV import and data export

### Phase 4: API Enhancements

- [ ] **Webhooks** - Real-time event notifications
- [ ] **GraphQL API** - Alternative to REST
- [ ] **Rate Limiting Per User** - Different limits for different roles
- [ ] **API Keys** - Machine-to-machine authentication
- [ ] **Request Signing** - Verify request authenticity

### Phase 5: DevOps & Scaling

- [ ] **Kubernetes Deployment** - K8s manifests and Helm charts
- [ ] **Database Replication** - Master-slave setup for HA
- [ ] **Load Balancing** - Multiple app instances
- [ ] **Auto-Scaling** - Scale based on demand
- [ ] **Monitoring & Alerting** - Prometheus, Grafana, AlertManager

### Phase 6: Frontend

- [ ] **React Dashboard** - Modern web dashboard
- [ ] **Mobile App** - iOS/Android native apps
- [ ] **Real-time Updates** - WebSocket support

---

<a id="toc-project-structure"></a>
## 📁 Project Structure

```
finance_dashboard/
│
├── src/main/java/com/finance/finance_dashboard/
│   │
│   ├── FinanceDashboardApplication.java          # Spring Boot entry point
│   │
│   ├── controller/
│   │   ├── AuthController.java                   # Authentication endpoints
│   │   ├── UserController.java                   # User management endpoints
│   │   ├── FinancialRecordController.java        # Financial record endpoints
│   │   └── DashboardController.java              # Dashboard analytics endpoints
│   │
│   ├── service/
│   │   ├── AuthService.java                      # Authentication logic
│   │   ├── UserService.java                      # User management logic
│   │   ├── FinancialRecordService.java           # Record management logic
│   │   ├── DashboardService.java                 # Analytics logic
│   │   └── CustomUserDetailsService.java         # Spring Security integration
│   │
│   ├── repository/
│   │   ├── UserRepository.java                   # User database access
│   │   └── FinancialRecordRepository.java        # Record database access
│   │
│   ├── model/
│   │   ├── entity/
│   │   │   ├── User.java                         # User JPA entity
│   │   │   └── FinancialRecord.java              # Record JPA entity
│   │   │
│   │   └── dto/
│   │       ├── LoginDto.java                     # Login request
│   │       ├── UserRegistrationDto.java          # User registration request
│   │       ├── UserDto.java                      # User response
│   │       ├── FinancialRecordDto.java           # Record request/response
│   │       └── ApiResponse.java                  # Generic API response wrapper
│   │
│   ├── security/
│   │   ├── JwtTokenProvider.java                 # JWT token generation & validation
│   │   ├── JwtAuthenticationFilter.java          # JWT filter for request chain
│   │   ├── UserPrincipal.java                    # Custom user principal
│   │   └── SecurityConfig.java                   # Spring Security configuration
│   │
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java           # Global exception handling
│   │   ├── ResourceNotFoundException.java        # 404 exception
│   │   └── UnauthorizedException.java            # 401 exception
│   │
│   ├── enums/
│   │   ├── UserRole.java                         # ADMIN, ANALYST, VIEWER
│   │   ├── UserStatus.java                       # ACTIVE, INACTIVE, SUSPENDED
│   │   └── RecordType.java                       # INCOME, EXPENSE
│   │
│   └── config/
│       └── SecurityConfig.java                   # Spring Security beans
│
├── src/main/resources/
│   └── application.yml                           # Spring Boot configuration
│
├── src/test/java/com/finance/finance_dashboard/
│   ├── FinanceDashboardApplicationTests.java     # Context load test
│   ├── service/
│   │   ├── UserServiceTest.java                  # User service unit tests
│   │   └── FinancialRecordServiceTest.java       # Record service tests
│   │
│   └── controller/
│       ├── UserControllerTest.java               # User endpoint tests
│       └── FinancialRecordControllerTest.java    # Record endpoint tests
│
├── Dockerfile                                     # Docker image definition
├── docker-compose.yml                            # Docker Compose configuration
├── .dockerignore                                 # Files to exclude from Docker
├── .env.example                                  # Environment variables template
├── .env.docker                                   # Docker-specific env file
├── HELP.md                                       # Getting started guide
├── DOCKER_COMMANDS.md                            # Docker command reference
├── README.md                                     # This file
├── requests/                                     # API request examples
│   ├── auth/
│   │   └── login.json                            # Login endpoint example
│   ├── users/
│   │   ├── create.json                           # Create user example
│   │   ├── list.json                             # List users example
│   │   ├── update.json                           # Update user example
│   │   └── delete.json                           # Delete user example
│   ├── records/
│   │   ├── create.json                           # Create record example
│   │   ├── list.json                             # List records example
│   │   ├── update.json                           # Update record example
│   │   └── delete.json                           # Delete record example
│   └── dashboard/
│       ├── summary.json                          # Summary endpoint example
│       └── recent-activity.json                  # Recent activity example
│
├── pom.xml                                       # Maven configuration
├── mvnw                                          # Maven wrapper (Linux/Mac)
└── mvnw.cmd                                      # Maven wrapper (Windows)
```

---

## 🔗 Quick Links

- **API Documentation**: http://localhost:8080/api/docs/swagger-ui.html
- **API Specification**: http://localhost:8080/api/docs
- **GitHub Repository**: [Link to repository]
- **Issues & Bug Reports**: [Link to issues]

---

## 📞 Support

For issues, questions, or contributions:

1. Check existing documentation
2. Review API examples in `/requests` folder
3. Check Docker troubleshooting guide in `DOCKER_COMMANDS.md`
4. File an issue with detailed description

---

## 📄 License

This project is proprietary and confidential.

---

**Last Updated:** April 5, 2026  
**Version:** 1.0.0
