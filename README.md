# 🍬 Sweet Shop Management System

A full-stack web application for managing a sweet shop with inventory management, user authentication, and purchase tracking capabilities.

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Design Patterns](#design-patterns)
- [My AI Usage](#my-ai-usage)

## 🎯 Overview

The Sweet Shop Management System is a comprehensive e-commerce platform designed for sweet shop businesses. It provides a complete solution for managing sweet inventory, processing customer purchases, and handling user authentication with role-based access control.

### Key Objectives
- **Inventory Management**: Track sweet quantities, prices, and categories
- **User Management**: Secure authentication with JWT tokens
- **Purchase Processing**: Handle customer orders with stock validation
- **Admin Dashboard**: Manage products, restock inventory, view statistics

## ✨ Features

### For Customers (USER Role)
- 🔐 Secure registration and login
- 🔍 Browse and search sweets by name, category, or description
- 🎯 Filter sweets by category and price range
- 🛒 Purchase sweets with real-time stock validation
- 📜 View purchase history

### For Administrators (ADMIN Role)
- 📦 Full CRUD operations on sweets
- 📊 Inventory management with restock functionality
- 👥 User management capabilities
- 📈 View all purchases and system statistics

## 🛠 Technology Stack

### Backend
| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming Language |
| Spring Boot | 3.2.0 | Application Framework |
| Spring Security | 6.x | Authentication & Authorization |
| Spring Data JPA | 3.2.0 | Data Persistence |
| PostgreSQL | 15+ | Production Database |
| H2 Database | - | Testing Database |
| JWT (jjwt) | 0.12.3 | Token-based Authentication |
| Maven | 3.9+ | Build Tool |

### Frontend
| Technology | Version | Purpose |
|------------|---------|---------|
| React | 18.2.0 | UI Framework |
| React Router DOM | 6.21.0 | Client-side Routing |
| Axios | 1.6.2 | HTTP Client |
| React Toastify | 9.1.3 | Toast Notifications |
| Jest | 29.x | Testing Framework |
| React Testing Library | 14.x | Component Testing |

## 🏗 Architecture

### Backend Architecture
```
┌─────────────────────────────────────────────────────────────┐
│                      Presentation Layer                      │
│                       (Controllers)                          │
├─────────────────────────────────────────────────────────────┤
│                       Service Layer                          │
│                   (Business Logic)                           │
├─────────────────────────────────────────────────────────────┤
│                      Repository Layer                        │
│                    (Data Access)                             │
├─────────────────────────────────────────────────────────────┤
│                        Database                              │
│                     (PostgreSQL)                             │
└─────────────────────────────────────────────────────────────┘
```

### Frontend Architecture
```
┌─────────────────────────────────────────────────────────────┐
│                         Pages                                │
│        (Login, Register, Dashboard, Admin Panel)             │
├─────────────────────────────────────────────────────────────┤
│                       Components                             │
│         (Navbar, SweetCard, PurchaseModal, etc.)             │
├─────────────────────────────────────────────────────────────┤
│                       Services                               │
│          (API calls, Auth Service, Sweet Service)            │
├─────────────────────────────────────────────────────────────┤
│                        Context                               │
│                    (Auth Context)                            │
└─────────────────────────────────────────────────────────────┘
```

## 🚀 Getting Started

### Prerequisites
- JDK 17 or higher
- Maven 3.9+
- Node.js 18+
- npm 9+
- PostgreSQL 15+ (or use H2 for development)

### Database Setup

1. Create PostgreSQL database:
```sql
CREATE DATABASE sweetshop;
CREATE USER sweetshop_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE sweetshop TO sweetshop_user;
```

2. The schema will be auto-created by Hibernate on first run.

### Backend Setup

```bash
# Navigate to backend directory
cd backend

# Install dependencies and build
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend server will start at `http://localhost:8080`

### Frontend Setup

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm start
```

The frontend will be available at `http://localhost:3000`

### Default Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| User | demo | demo123 |

## 📚 API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "password123"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "johndoe",
    "role": "USER"
  }
}
```

### Sweet Endpoints

#### Get All Sweets
```http
GET /api/sweets
Authorization: Bearer <token>
```

#### Get Sweet by ID
```http
GET /api/sweets/{id}
Authorization: Bearer <token>
```

#### Search Sweets
```http
GET /api/sweets/search?keyword=chocolate
Authorization: Bearer <token>
```

#### Create Sweet (Admin Only)
```http
POST /api/sweets
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "name": "Dark Chocolate",
  "category": "Chocolate",
  "price": 5.99,
  "quantity": 100,
  "description": "Premium dark chocolate"
}
```

#### Update Sweet (Admin Only)
```http
PUT /api/sweets/{id}
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "name": "Updated Name",
  "price": 6.99
}
```

#### Delete Sweet (Admin Only)
```http
DELETE /api/sweets/{id}
Authorization: Bearer <admin_token>
```

#### Restock Sweet (Admin Only)
```http
PATCH /api/sweets/{id}/restock
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "quantity": 50
}
```

### Purchase Endpoints

#### Make Purchase
```http
POST /api/purchases
Authorization: Bearer <token>
Content-Type: application/json

{
  "sweetId": 1,
  "quantity": 3
}
```

#### Get Purchase History
```http
GET /api/purchases/history
Authorization: Bearer <token>
```

### Category Endpoints

#### Get All Categories
```http
GET /api/categories
Authorization: Bearer <token>
```

## 🧪 Testing

### Backend Testing

```bash
cd backend

# Run all tests
mvn test

# Run tests with coverage
mvn test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

#### Test Types
- **Unit Tests**: Service layer tests with Mockito
- **Integration Tests**: Controller tests with MockMvc
- **Repository Tests**: Data layer tests with @DataJpaTest

### Frontend Testing

```bash
cd frontend

# Run all tests
npm test

# Run tests with coverage
npm test -- --coverage

# Run tests in watch mode
npm test -- --watch
```

#### Test Types
- **Component Tests**: React Testing Library
- **Service Tests**: Jest mocks for API calls
- **Integration Tests**: Full component rendering with providers

## 📁 Project Structure

```
sweet-shop-management/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/sweetshop/
│   │   │   │   ├── config/           # Configuration classes
│   │   │   │   ├── controller/       # REST controllers
│   │   │   │   ├── dto/              # Data Transfer Objects
│   │   │   │   ├── entity/           # JPA entities
│   │   │   │   ├── exception/        # Custom exceptions
│   │   │   │   ├── repository/       # JPA repositories
│   │   │   │   ├── security/         # JWT & Security
│   │   │   │   └── service/          # Business logic
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/                     # Test classes
│   └── pom.xml
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/               # Reusable components
│   │   │   ├── common/               # Navbar, Loading, etc.
│   │   │   └── sweet/                # Sweet-related components
│   │   ├── context/                  # React Context
│   │   ├── pages/                    # Page components
│   │   ├── services/                 # API services
│   │   └── tests/                    # Test files
│   └── package.json
├── database/
│   ├── schema.sql                    # Database schema
│   └── sample-data.sql               # Sample data
└── README.md
```

## 🎨 Design Patterns

### Backend Patterns

1. **Repository Pattern**: Data access abstraction through Spring Data JPA
2. **Service Layer Pattern**: Business logic encapsulation
3. **DTO Pattern**: Decoupling entities from API responses
4. **Builder Pattern**: Used in entity construction
5. **Singleton Pattern**: Spring beans are singletons by default

### SOLID Principles Applied

- **Single Responsibility**: Each class has one reason to change
- **Open/Closed**: Easily extensible without modification
- **Liskov Substitution**: Interfaces used for abstraction
- **Interface Segregation**: Focused interfaces (Repository per entity)
- **Dependency Inversion**: Constructor injection throughout

### Frontend Patterns

1. **Component Composition**: Small, reusable components
2. **Container/Presenter**: Separation of logic and UI
3. **Context API**: Global state management
4. **Custom Hooks**: Reusable stateful logic (useAuth)

## 🤖 My AI Usage

This project was developed with AI assistance to demonstrate modern software development practices. Here's how AI was utilized:

### AI-Assisted Development Areas

1. **Architecture Design**
   - AI helped design the layered architecture
   - Suggested best practices for Spring Boot project structure
   - Recommended React component organization

2. **Code Generation**
   - Entity classes with proper JPA annotations
   - DTOs for clean API contracts
   - Service layer with business logic
   - RESTful controllers with proper HTTP semantics
   - JWT authentication implementation
   - React components with hooks

3. **Testing**
   - Unit test creation with appropriate mocking
   - Integration test setup with test containers
   - Frontend component testing strategies

4. **Documentation**
   - API documentation
   - README structure and content
   - Code comments and JavaDoc

### Human Decision Points

- Technology stack selection
- Feature prioritization
- Business logic validation rules
- UI/UX design decisions
- Security requirements

### Learning Outcomes

Through AI collaboration, this project demonstrates:
- Clean code architecture
- Industry-standard security practices
- Comprehensive testing approaches
- Modern React patterns
- Spring Boot best practices

---

## 📄 License

This project is created for educational purposes as part of a placement project.

## 👨‍💻 Author

Created as a Sweet Shop Management System demonstration project.

---

⭐ If you found this project helpful, please consider giving it a star!
