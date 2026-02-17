#!/bin/bash

# Baithak ERP Quick Start Script
# This script helps you quickly set up and run the application

set -e

echo "========================================="
echo "  Baithak ERP - Quick Start Script"
echo "========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check Java
echo "Checking Java installation..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -ge "21" ]; then
        echo -e "${GREEN}✓ Java $JAVA_VERSION found${NC}"
    else
        echo -e "${RED}✗ Java 21 or higher is required. Current version: $JAVA_VERSION${NC}"
        exit 1
    fi
else
    echo -e "${RED}✗ Java is not installed${NC}"
    exit 1
fi

# Check Maven
echo "Checking Maven installation..."
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn -version | head -n 1 | awk '{print $3}')
    echo -e "${GREEN}✓ Maven $MVN_VERSION found${NC}"
else
    echo -e "${RED}✗ Maven is not installed${NC}"
    exit 1
fi

# Check MySQL
echo "Checking MySQL installation..."
if command -v mysql &> /dev/null; then
    echo -e "${GREEN}✓ MySQL found${NC}"
else
    echo -e "${YELLOW}⚠ MySQL not found. Please ensure MySQL is installed and running${NC}"
fi

echo ""
echo "========================================="
echo "  Setup Options"
echo "========================================="
echo "1. Docker Setup (Recommended)"
echo "2. Local Development Setup"
echo "3. Build Only"
echo "4. Exit"
echo ""
read -p "Choose an option [1-4]: " choice

case $choice in
    1)
        echo ""
        echo "Starting Docker setup..."
        if command -v docker &> /dev/null && command -v docker-compose &> /dev/null; then
            echo "Building and starting services..."
            docker-compose up -d
            echo ""
            echo -e "${GREEN}✓ Services started successfully!${NC}"
            echo ""
            echo "Access the application at:"
            echo "  - API: http://localhost:8080"
            echo "  - Swagger: http://localhost:8080/swagger-ui.html"
            echo "  - Health: http://localhost:8080/actuator/health"
            echo ""
            echo "View logs with: docker-compose logs -f"
        else
            echo -e "${RED}✗ Docker or Docker Compose not found${NC}"
            exit 1
        fi
        ;;
    2)
        echo ""
        echo "Starting local development setup..."
        echo "Please ensure MySQL is running and database 'baithak_erp' exists"
        read -p "Press Enter to continue or Ctrl+C to cancel..."
        
        echo "Building project..."
        mvn clean install -DskipTests
        
        echo ""
        echo "Starting application..."
        mvn spring-boot:run
        ;;
    3)
        echo ""
        echo "Building project..."
        mvn clean install
        echo ""
        echo -e "${GREEN}✓ Build successful!${NC}"
        echo "Run with: java -jar target/baithak-erp-1.0.0.jar"
        ;;
    4)
        echo "Exiting..."
        exit 0
        ;;
    *)
        echo -e "${RED}Invalid option${NC}"
        exit 1
        ;;
esac
