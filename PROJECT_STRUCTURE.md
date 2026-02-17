# Baithak ERP - Project Structure

This document provides a comprehensive overview of the project structure and organization.

## 📁 Root Directory Structure

```
baithak-erp/
├── src/                            # Source code directory
│   ├── main/                       # Main application code
│   │   ├── java/                   # Java source files
│   │   │   └── com/baithak/        # Base package
│   │   └── resources/              # Application resources
│   └── test/                       # Test code (to be implemented)
├── target/                         # Compiled code (generated)
├── .gitignore                      # Git ignore rules
├── Dockerfile                      # Docker image definition
├── README.md                       # Project documentation
├── SETUP.md                        # Detailed setup guide
├── docker-compose.yml              # Docker services configuration
├── pom.xml                         # Maven project configuration
├── start.sh                        # Unix/Linux start script
└── start.bat                       # Windows start script
```

## 🏗️ Source Code Structure

### Java Package Organization

```
com/baithak/
├── BaithakApplication.java         # Main application entry point
├── config/                         # Configuration classes
│   ├── CorsConfig.java            # CORS configuration
│   ├── JpaConfig.java             # JPA/Hibernate configuration
│   ├── OpenApiConfig.java         # Swagger/OpenAPI setup
│   └── SecurityConfiguration.java  # Spring Security setup
├── security/                       # Security components
│   ├── controller/
│   │   └── AuthController.java    # Authentication endpoints
│   ├── dto/
│   │   ├── LoginRequest.java      # Login request DTO
│   │   └── LoginResponse.java     # Login response DTO
│   ├── entity/
│   │   └── User.java              # User entity
│   ├── filter/
│   │   └── JwtAuthenticationFilter.java  # JWT validation filter
│   ├── repository/
│   │   └── UserRepository.java    # User data access
│   └── service/
│       ├── AuthenticationService.java    # Auth business logic
│       ├── CustomUserDetailsService.java # User details service
│       └── JwtService.java        # JWT token operations
├── tenant/                         # Multi-tenancy support
│   ├── TenantContext.java         # Thread-local tenant storage
│   ├── TenantFilter.java          # Tenant extraction filter
│   ├── CurrentTenantIdentifierResolverImpl.java  # Hibernate tenant resolver
│   └── SchemaMultiTenantConnectionProvider.java  # Connection provider
├── common/                         # Shared utilities
│   ├── exception/                  # Custom exceptions
│   │   ├── BusinessException.java
│   │   ├── ErrorResponse.java     # Error response model
│   │   ├── GlobalExceptionHandler.java  # Central error handling
│   │   ├── ResourceNotFoundException.java
│   │   ├── UnauthorizedException.java
│   │   └── ValidationException.java
│   ├── response/
│   │   └── ApiResponse.java       # Generic API response wrapper
│   └── util/
│       └── CorrelationIdFilter.java  # Request correlation tracking
└── modules/                        # Business domain modules
    ├── sadsya/                     # Student module
    │   ├── controller/
    │   │   └── SadsyaController.java    # REST endpoints
    │   ├── dto/
    │   │   ├── SadsyaCreateRequest.java
    │   │   ├── SadsyaResponse.java
    │   │   └── SadsyaUpdateRequest.java
    │   ├── entity/
    │   │   └── Sadsya.java         # JPA entity
    │   ├── mapper/
    │   │   └── SadsyaMapper.java   # MapStruct mapper
    │   ├── repository/
    │   │   └── SadsyaRepository.java    # Data access
    │   └── service/
    │       └── SadsyaService.java  # Business logic
    ├── nirupankarte/               # Teacher module
    │   └── entity/
    │       └── Nirupankarte.java
    ├── baithak/                    # Class module
    │   └── entity/
    │       └── Baithak.java
    └── attendance/                 # Attendance module
        └── entity/
            └── Attendance.java
```

### Resources Structure

```
resources/
├── application.yml                 # Main configuration file
├── logback-spring.xml             # Logging configuration
└── db/
    └── migration/                 # Flyway database migrations
        └── V1__Initial_Schema.sql # Initial database schema
```

## 🎯 Module Structure Pattern

Each business module follows this consistent pattern:

```
module-name/
├── controller/        # REST API endpoints
│   └── *Controller.java
├── dto/              # Data Transfer Objects
│   ├── *CreateRequest.java
│   ├── *UpdateRequest.java
│   └── *Response.java
├── entity/           # JPA entities (database models)
│   └── *.java
├── mapper/           # MapStruct mappers (DTO ↔ Entity)
│   └── *Mapper.java
├── repository/       # Spring Data JPA repositories
│   └── *Repository.java
└── service/          # Business logic layer
    └── *Service.java
```

## 📦 Key Components Explained

### Configuration Layer
- **SecurityConfiguration**: Sets up JWT authentication, authorization rules, and security filters
- **OpenApiConfig**: Configures Swagger UI and API documentation
- **CorsConfig**: Handles Cross-Origin Resource Sharing
- **JpaConfig**: Configures JPA/Hibernate with multi-tenancy support

### Security Layer
- **JwtService**: Generates and validates JWT tokens
- **JwtAuthenticationFilter**: Intercepts requests to validate tokens
- **AuthenticationService**: Handles login and token refresh logic
- **User**: Entity representing system users with roles

### Multi-Tenancy Layer
- **TenantContext**: ThreadLocal storage for current tenant
- **TenantFilter**: Extracts tenant ID from request headers
- **CurrentTenantIdentifierResolverImpl**: Provides tenant ID to Hibernate
- **SchemaMultiTenantConnectionProvider**: Manages database connections per tenant

### Common Layer
- **GlobalExceptionHandler**: Centralized exception handling
- **ApiResponse**: Standardized response wrapper for all APIs
- **CorrelationIdFilter**: Adds correlation IDs for request tracking
- **Custom Exceptions**: Domain-specific exception types

### Business Modules
Each module represents a business domain:
- **Sadsya**: Student management
- **Nirupankarte**: Teacher management
- **Baithak**: Class/session management
- **Attendance**: Attendance tracking

## 🔄 Request Flow

```
1. HTTP Request
   ↓
2. CorrelationIdFilter (adds correlation ID)
   ↓
3. TenantFilter (extracts tenant ID)
   ↓
4. JwtAuthenticationFilter (validates token)
   ↓
5. Controller (REST endpoint)
   ↓
6. Service (business logic)
   ↓
7. Repository (database access)
   ↓
8. Response wrapped in ApiResponse
   ↓
9. GlobalExceptionHandler (if error occurs)
```

## 📊 Database Schema

### Core Tables
- **users**: System users with authentication details
- **sadsya**: Student records
- **nirupankarte**: Teacher records
- **baithak**: Class/session information
- **baithak_type**: Subject/type definitions
- **baithakroom**: Classroom information
- **baithak_enrollment**: Student enrollment in classes
- **attendance**: Attendance records

### Relationships
```
nirupankarte (1) ─→ (N) baithak
baithak_type (1) ─→ (N) baithak
baithakroom (1) ─→ (N) baithak
baithak (1) ─→ (N) baithak_enrollment
sadsya (1) ─→ (N) baithak_enrollment
baithak (1) ─→ (N) attendance
sadsya (1) ─→ (N) attendance
```

## 🔐 Security Implementation

### JWT Token Flow
```
1. User sends credentials to /api/auth/login
2. AuthenticationService validates credentials
3. JwtService generates access_token and refresh_token
4. Tokens returned to client
5. Client includes token in Authorization header: Bearer <token>
6. JwtAuthenticationFilter validates token on each request
7. User context set in SecurityContext
8. Controller checks @PreAuthorize annotations
```

### Role Hierarchy
```
SUPER_ADMIN (highest)
    └─ ADMIN
        └─ NIRUPANKARTE
            └─ SADSYA (lowest)
```

## 🛠️ Technology Stack

### Core Framework
- **Spring Boot 3.2.1**: Main framework
- **Java 21**: Programming language
- **Maven**: Build tool

### Spring Modules
- **Spring Web**: REST API
- **Spring Data JPA**: Database access
- **Spring Security**: Authentication/Authorization
- **Spring Validation**: Input validation

### Database
- **MySQL 8.0**: Primary database
- **Flyway**: Schema migration
- **HikariCP**: Connection pooling

### Libraries
- **Lombok**: Reduce boilerplate code
- **MapStruct**: DTO mapping
- **JJWT**: JWT token handling
- **SpringDoc OpenAPI**: API documentation

### DevOps
- **Docker**: Containerization
- **Docker Compose**: Multi-container orchestration

## 📝 Development Guidelines

### Adding a New Module

1. Create package structure:
```
modules/new-module/
├── controller/
├── dto/
├── entity/
├── mapper/
├── repository/
└── service/
```

2. Create entity with JPA annotations
3. Create repository extending JpaRepository
4. Create DTOs for requests/responses
5. Create MapStruct mapper
6. Implement service with business logic
7. Create controller with REST endpoints
8. Add database migration script

### Adding a New Endpoint

1. Add method in Controller with proper annotations
2. Implement business logic in Service
3. Add security annotation (@PreAuthorize)
4. Document with Swagger annotations
5. Add validation annotations on DTOs
6. Test with Postman/Swagger UI

## 🚀 Build & Deployment

### Local Build
```bash
mvn clean install
```

### Docker Build
```bash
docker build -t baithak-erp:1.0.0 .
```

### Run Tests
```bash
mvn test
```

### Generate Reports
```bash
mvn site
```

## 📚 Additional Resources

- **API Documentation**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health
- **Postman Collection**: Baithak-ERP.postman_collection.json

---

**For detailed setup instructions, see SETUP.md**
