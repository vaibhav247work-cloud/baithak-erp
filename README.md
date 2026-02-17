# Baithak ERP - Enterprise Resource Planning System

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-Proprietary-blue.svg)]()

A modern, enterprise-grade ERP system built with Spring Boot 3.x, featuring multi-tenancy support, JWT authentication, and comprehensive API documentation.

## 🎯 Features

- **Multi-Tenancy**: Schema-based multi-tenancy with easy configuration
- **Security**: JWT-based authentication with role-based authorization
- **Modern Architecture**: Clean layered architecture following SOLID principles
- **API Documentation**: Interactive Swagger/OpenAPI documentation
- **Database Migration**: Flyway for version-controlled schema management
- **Production Ready**: Docker support with optimized configuration
- **Logging**: Structured logging with correlation ID tracking
- **Validation**: Comprehensive input validation with custom error messages

## 📋 Prerequisites

- Java 21 or higher
- Maven 3.9+
- MySQL 8.0+
- Docker & Docker Compose (optional)

## 🚀 Quick Start

### Option 1: Using Docker (Recommended)

```bash
# Clone the repository
git clone <repository-url>
cd baithak-erp

# Build and run with Docker Compose
docker-compose up -d

# Check application status
docker-compose ps

# View logs
docker-compose logs -f baithak-app
```

The application will be available at:
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/api-docs

### Option 2: Local Development

```bash
# 1. Create MySQL database
mysql -u root -p
CREATE DATABASE baithak_erp;
exit;

# 2. Update application.yml with your MySQL credentials
# Edit: src/main/resources/application.yml

# 3. Build the project
mvn clean install

# 4. Run the application
mvn spring-boot:run

# Or run the JAR directly
java -jar target/baithak-erp-1.0.0.jar
```

## 🏗️ Project Structure

```
com.baithak
├── config                  # Configuration classes
│   ├── SecurityConfiguration
│   ├── OpenApiConfig
│   ├── CorsConfig
│   └── JpaConfig
├── security               # Security components
│   ├── entity            # User entity
│   ├── service           # JWT & Auth services
│   ├── filter            # JWT filter
│   └── controller        # Auth endpoints
├── tenant                # Multi-tenancy support
│   ├── TenantContext
│   ├── TenantFilter
│   └── SchemaMultiTenantConnectionProvider
├── common                # Shared utilities
│   ├── exception        # Custom exceptions
│   ├── response         # API response wrappers
│   └── util             # Utility classes
└── modules              # Business modules
    ├── sadsya          # Student management
    ├── nirupankarte    # Teacher management
    ├── baithak         # Class management
    ├── attendance      # Attendance tracking
    ├── billing         # Billing module
    └── request         # Request management
```

## 🔐 Authentication

### Login

```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin@123"
}
```

Response:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "token_type": "Bearer",
    "expires_in": 86400,
    "user_info": {
      "id": 1,
      "username": "admin",
      "email": "admin@baithak.com",
      "role": "SUPER_ADMIN"
    }
  }
}
```

### Using JWT Token

Include the token in the Authorization header:
```bash
Authorization: Bearer <access_token>
```

## 📚 API Documentation

Access Swagger UI for interactive API documentation:
- URL: http://localhost:8080/swagger-ui.html
- Click "Authorize" button
- Enter: `Bearer <your_access_token>`

## 🎭 Multi-Tenancy

The system supports schema-based multi-tenancy. To specify a tenant:

```bash
# Include tenant header in requests
X-Tenant-ID: tenant1

# Example
curl -X GET http://localhost:8080/api/sadsya \
  -H "Authorization: Bearer <token>" \
  -H "X-Tenant-ID: tenant1"
```

## 👥 User Roles

- **SUPER_ADMIN**: Full system access
- **ADMIN**: Administrative access
- **NIRUPANKARTE**: Teacher role
- **SADSYA**: Student role

## 🔧 Configuration

### Application Properties

Edit `src/main/resources/application.yml`:

```yaml
spring:
  profiles:
    active: dev  # or prod

app:
  security:
    jwt:
      secret: <your-secret-key>
      expiration: 86400000  # 24 hours
  multitenancy:
    strategy: SCHEMA  # or DATABASE
```

### Environment Variables (Production)

```bash
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:mysql://localhost:3306/baithak_erp
DB_USERNAME=baithak
DB_PASSWORD=your_secure_password
```

## 📦 Building for Production

```bash
# Build JAR
mvn clean package -DskipTests

# Build Docker image
docker build -t baithak-erp:1.0.0 .

# Run container
docker run -d \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_URL=jdbc:mysql://mysql:3306/baithak_erp \
  -e DB_USERNAME=baithak \
  -e DB_PASSWORD=secure_pass \
  --name baithak-erp \
  baithak-erp:1.0.0
```

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=SadsyaServiceTest

# Run with coverage
mvn clean test jacoco:report
```

## 📊 Database Schema

The system uses Flyway for database migrations. Migrations are located in:
```
src/main/resources/db/migration/
```

To create a new migration:
```
V{version}__{description}.sql
Example: V2__Add_Grades_Table.sql
```

## 🔍 Monitoring & Health

- **Health Check**: http://localhost:8080/actuator/health
- **Info**: http://localhost:8080/actuator/info
- **Metrics**: http://localhost:8080/actuator/metrics

## 🐛 Troubleshooting

### Common Issues

1. **Port 8080 already in use**
   ```bash
   # Change port in application.yml
   server:
     port: 8081
   ```

2. **Database connection failed**
   - Verify MySQL is running
   - Check credentials in application.yml
   - Ensure database exists

3. **Flyway migration failed**
   ```bash
   # Clean and retry
   mvn flyway:clean flyway:migrate
   ```

## 📝 API Examples

### Create Sadsya (Student)

```bash
POST /api/sadsya
Authorization: Bearer <token>
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1234567890",
  "enrollmentNumber": "ERP001",
  "enrollmentDate": "2024-01-15"
}
```

### Get All Sadsya with Pagination

```bash
GET /api/sadsya?page=0&size=10&sortBy=firstName&sortDir=ASC
Authorization: Bearer <token>
```

### Search Sadsya

```bash
GET /api/sadsya/search?query=john&page=0&size=10
Authorization: Bearer <token>
```

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is proprietary software. All rights reserved.

## 👨‍💻 Development Team

Baithak Development Team
- Email: dev@baithak.com
- Website: https://baithak.com

## 📞 Support

For support, email support@baithak.com or open an issue in the repository.

---

**Built with ❤️ using Spring Boot 3.x and Java 21**
