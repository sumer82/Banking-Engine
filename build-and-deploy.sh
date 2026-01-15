#!/bin/bash

# Mini Bank Application Docker Build and Deploy Script
set -e

echo "🏦 Starting Mini Bank Application Build and Deploy Process..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# Step 1: Clean previous builds
echo "🧹 Cleaning previous builds..."
docker-compose down -v 2>/dev/null || true
docker system prune -f

# Step 2: Build all Spring Boot applications
echo "🔨 Building Spring Boot applications..."

services=("eureka-server" "gateway-service" "user-service" "position-service" "notification-service")

for service in "${services[@]}"; do
    print_status "Building $service..."
    cd backend/$service
    if [[ "$OSTYPE" == "msys" ]] || [[ "$OSTYPE" == "win32" ]]; then
        ./mvnw.cmd clean package -DskipTests
    else
        ./mvnw clean package -DskipTests
    fi
    cd ../..
done

# Step 3: Build and start all services
print_status "Starting all services with Docker Compose..."
docker-compose up --build -d

# Step 4: Wait for services to be ready
print_status "Waiting for services to start..."
sleep 30

# Step 5: Check service health
echo "🏥 Checking service health..."
services_to_check=(
    "http://localhost:8761/actuator/health:Eureka Server"
    "http://localhost:8080/actuator/health:Gateway Service"
    "http://localhost:8081/actuator/health:User Service"
    "http://localhost:8082/actuator/health:Position Service"
    "http://localhost:8083/actuator/health:Notification Service"
)

for service_check in "${services_to_check[@]}"; do
    IFS=':' read -r url name <<< "$service_check"
    if curl -s "$url" > /dev/null 2>&1; then
        print_status "$name is healthy"
    else
        print_warning "$name is not responding yet"
    fi
done

# Step 6: Show running services
echo "📋 Running services:"
docker-compose ps

print_status "🚀 Mini Bank Application is ready!"
echo ""
echo "📌 Access Points:"
echo "   Frontend: http://localhost:3000"
echo "   Gateway: http://localhost:8080"
echo "   Eureka: http://localhost:8761"
echo ""
echo "🔧 To stop all services: docker-compose down"
echo "🔧 To view logs: docker-compose logs -f [service-name]"
echo "🔧 To restart: docker-compose restart [service-name]" 