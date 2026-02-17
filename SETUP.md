# Baithak ERP - Detailed Setup Guide

## 📋 Table of Contents
1. [Prerequisites](#prerequisites)
2. [Local Development Setup](#local-development-setup)
3. [Docker Setup](#docker-setup)
4. [Database Configuration](#database-configuration)
5. [Running the Application](#running-the-application)
6. [Testing the APIs](#testing-the-apis)
7. [Troubleshooting](#troubleshooting)

## 🔧 Prerequisites

### Required Software
- **Java Development Kit (JDK) 21**
  - Download: https://adoptium.net/
  - Verify: `java -version`
  
- **Apache Maven 3.9+**
  - Download: https://maven.apache.org/download.cgi
  - Verify: `mvn -version`
  
- **MySQL 8.0+**
  - Download: https://dev.mysql.com/downloads/
  - Verify: `mysql --version`

### Optional Software
- **Docker Desktop** (for containerized setup)
  - Download: https://www.docker.com/products/docker-desktop
  - Verify: `docker --version` and `docker-compose --version`
  
- **Postman** (for API testing)
  - Download: https://www.postman.com/downloads/

## 🚀 Local Development Setup

### Step 1: Clone the Repository
```bash
# Clone the project (replace with actual repository URL)
git clone <repository-url>
cd baithak-erp
```

### Step 2: Configure MySQL Database

#### Option A: Using MySQL Command Line
```bash
# Start MySQL
mysql -u root -p

# Create database
CREATE DATABASE baithak_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Create user (optional)
CREATE USER 'baithak'@'localhost' IDENTIFIED BY 'baithak_secure_pass';
GRANT ALL PRIVILEGES ON baithak_erp.* TO 'baithak'@'localhost';
FLUSH PRIVILEGES;

# Exit MySQL
EXIT;
```

#### Option B: Using MySQL Workbench
1. Open MySQL Workbench
2. Connect to your MySQL instance
3. Execute: `CREATE DATABASE baithak_erp;`

### Step 3: Configure Application Properties

Edit `src/main/resources/application.yml`:

```yaml
spring:
  profiles:
    active: dev
  
  datasource:
    url: jdbc:mysql://localhost:3306/baithak_erp?createDatabaseIfNotExist=true
    username: root  # Change to your MySQL username
    password: root  # Change to your MySQL password
```

### Step 4: Build the Project

```bash
# Clean and build
mvn clean install

# If build fails due to tests, skip them
mvn clean install -DskipTests
```

Expected output:
```
[INFO] BUILD SUCCESS
[INFO] Total time: 45.123 s
```

### Step 5: Run the Application

```bash
# Using Maven
mvn spring-boot:run

# OR using the JAR file
java -jar target/baithak-erp-1.0.0.jar
```

Wait for:
```
Started BaithakApplication in X.XXX seconds
```

### Step 6: Verify Installation

Open browser and navigate to:
- Health Check: http://localhost:8080/actuator/health
- Swagger UI: http://localhost:8080/swagger-ui.html

Expected health check response:
```json
{
  "status": "UP"
}
```

## 🐳 Docker Setup

### Step 1: Ensure Docker is Running
```bash
docker --version
docker-compose --version
```

### Step 2: Build and Start Services
```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Check status
docker-compose ps
```

### Step 3: Verify Services
```bash
# Check MySQL is running
docker-compose exec mysql mysql -uroot -proot -e "SHOW DATABASES;"

# Check application health
curl http://localhost:8080/actuator/health
```

### Step 4: Stop Services
```bash
# Stop services
docker-compose down

# Stop and remove volumes (WARNING: This deletes data)
docker-compose down -v
```

## 💾 Database Configuration

### Understanding Flyway Migrations

Flyway automatically manages database schema. Migrations are in:
```
src/main/resources/db/migration/
```

Files follow naming convention:
- `V1__Initial_Schema.sql` - Initial schema
- `V2__Add_New_Feature.sql` - Additional changes

### Manual Migration Commands

```bash
# Show migration info
mvn flyway:info

# Run migrations
mvn flyway:migrate

# Clean database (WARNING: Deletes all data)
mvn flyway:clean

# Repair migration history
mvn flyway:repair
```

### Creating New Migrations

1. Create file: `src/main/resources/db/migration/V{version}__{description}.sql`
   Example: `V2__Add_Grades_Table.sql`

2. Write SQL:
```sql
CREATE TABLE grades (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grade_name VARCHAR(50) NOT NULL,
    -- more columns...
);
```

3. Restart application to apply migration

## 🔐 Security Configuration

### Default Admin User
- Username: `admin`
- Password: `Admin@123`
- Role: `SUPER_ADMIN`

### Changing JWT Secret

For production, generate a new secret:
```bash
# Generate 256-bit secret
node -e "console.log(require('crypto').randomBytes(32).toString('base64'))"
```

Update in `application.yml`:
```yaml
app:
  security:
    jwt:
      secret: YOUR_NEW_SECRET_HERE
```

## 🧪 Testing the APIs

### Method 1: Using Swagger UI

1. Navigate to: http://localhost:8080/swagger-ui.html
2. Click "Authorize" button
3. Login to get token:
   - Try out `/api/auth/login`
   - Use: `admin` / `Admin@123`
4. Copy `access_token` from response
5. Enter in Authorize dialog: `Bearer YOUR_ACCESS_TOKEN`
6. Now you can test all APIs

### Method 2: Using Postman

1. Import collection: `Baithak-ERP.postman_collection.json`
2. Set environment variables:
   - `baseUrl`: http://localhost:8080
   - `tenantId`: public
3. Run "Login" request
4. Access token is auto-saved
5. Test other endpoints

### Method 3: Using cURL

```bash
# 1. Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "Admin@123"
  }'

# Save the access_token from response

# 2. Create Sadsya
curl -X POST http://localhost:8080/api/sadsya \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "X-Tenant-ID: public" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "enrollmentNumber": "ERP2024001"
  }'

# 3. Get All Sadsya
curl -X GET "http://localhost:8080/api/sadsya?page=0&size=10" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "X-Tenant-ID: public"
```

## 🔍 Troubleshooting

### Issue: Port 8080 Already in Use

**Solution 1:** Kill process using port
```bash
# Find process
lsof -ti:8080

# Kill process
kill -9 $(lsof -ti:8080)
```

**Solution 2:** Change application port
Edit `application.yml`:
```yaml
server:
  port: 8081
```

### Issue: MySQL Connection Refused

**Check if MySQL is running:**
```bash
# macOS/Linux
sudo systemctl status mysql

# Windows
services.msc  # Look for MySQL service
```

**Start MySQL:**
```bash
# macOS/Linux
sudo systemctl start mysql

# Windows (as Administrator)
net start MySQL80
```

### Issue: Flyway Migration Failed

**Check migration status:**
```bash
mvn flyway:info
```

**Repair migration:**
```bash
mvn flyway:repair
mvn flyway:migrate
```

**Clean and restart (WARNING: Deletes all data):**
```bash
mvn flyway:clean
mvn flyway:migrate
```

### Issue: Build Fails

**Clear Maven cache and rebuild:**
```bash
mvn clean install -U -DskipTests
```

**Check Java version:**
```bash
java -version
# Must be Java 21
```

### Issue: JWT Token Invalid

**Symptoms:**
- 401 Unauthorized errors
- "Invalid token" messages

**Solutions:**
1. Token might be expired (24-hour expiration)
   - Login again to get new token
2. Token format incorrect
   - Ensure format: `Bearer YOUR_TOKEN`
   - No extra spaces
3. Check JWT secret matches between environments

### Issue: Multi-tenancy Errors

**Verify tenant header:**
```bash
# Include in every request
-H "X-Tenant-ID: public"
```

**Check tenant exists:**
```sql
-- In MySQL
USE baithak_erp;
SHOW DATABASES LIKE 'tenant%';
```

## 📊 Monitoring & Logs

### View Application Logs

**Local Development:**
```bash
# Logs appear in console when running with Maven
mvn spring-boot:run
```

**Docker:**
```bash
# View logs
docker-compose logs -f baithak-app

# View last 100 lines
docker-compose logs --tail=100 baithak-app
```

**Production:**
```bash
# Logs location
/var/log/baithak-erp/application.log
/var/log/baithak-erp/error.log

# Tail logs
tail -f /var/log/baithak-erp/application.log
```

### Health Checks

```bash
# Application health
curl http://localhost:8080/actuator/health

# Metrics
curl http://localhost:8080/actuator/metrics
```

## 🎯 Next Steps

1. **Explore APIs**: Use Swagger UI to explore all available endpoints
2. **Create Test Data**: Use Postman collection to create sample data
3. **Setup Multi-tenancy**: Create additional tenant schemas
4. **Configure Production**: Update production properties for your environment
5. **Enable Monitoring**: Configure Prometheus/Grafana for metrics

## 📞 Support

For issues or questions:
- Check this guide first
- Review README.md
- Check logs for error messages
- Contact: dev@baithak.com

---

**Happy Coding! 🚀**
