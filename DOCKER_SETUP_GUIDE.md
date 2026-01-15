# 🏦 Mini Bank Application - Docker Setup Guide

This guide will help you containerize and run your Mini Bank application using Docker.

## 📋 Prerequisites

1. **Docker Desktop** - Install from [https://www.docker.com/products/docker-desktop](https://www.docker.com/products/docker-desktop)
2. **Java 17** - For building Spring Boot applications
3. **Node.js 18+** - For building React frontend
4. **Maven** - Should be available via included Maven wrapper

## 🏗️ Architecture Overview

Your application consists of:
- **5 Spring Boot Microservices**:
  - Eureka Server (Service Registry) - Port 8761
  - Gateway Service (API Gateway) - Port 8080
  - User Service (Authentication) - Port 8081
  - Position Service (Banking Operations) - Port 8082
  - Notification Service (Notifications) - Port 8083
- **React Frontend** - Port 3000
- **PostgreSQL Database** - Port 5432
- **Apache Kafka** - Port 9092 (with Zookeeper on 2181)

## 🚀 Quick Start

### Option 1: Smart Quick Start (Recommended)
```cmd
quick-start.bat
```
*Automatically detects if services exist and starts them, or builds if needed*

### Option 2: Service Manager (Interactive)
```cmd
manage-services.bat
```
*Interactive menu for all service management operations*

### Option 3: Full Build and Deploy
```cmd
build-and-deploy.bat
```
*Builds all services and deploys (preserves existing data)*

### Option 4: Rebuild Single Service
```cmd
rebuild-service.bat [service-name]
```
*Example: `rebuild-service.bat user-service`*

### Option 2: Manual Build

1. **Build Spring Boot Services:**
   ```cmd
   cd backend/eureka-server
   mvnw.cmd clean package -DskipTests
   cd ../gateway-service
   mvnw.cmd clean package -DskipTests
   cd ../user-service
   mvnw.cmd clean package -DskipTests
   cd ../position-service
   mvnw.cmd clean package -DskipTests
   cd ../notification-service
   mvnw.cmd clean package -DskipTests
   cd ../..
   ```

2. **Start All Services:**
   ```cmd
   docker-compose up --build
   ```

## 📊 Service Health Checks

After starting, verify services are running:

- **Eureka Server**: http://localhost:8761
- **Gateway Service**: http://localhost:8080/actuator/health
- **User Service**: http://localhost:8081/actuator/health
- **Position Service**: http://localhost:8082/actuator/health
- **Notification Service**: http://localhost:8083/actuator/health
- **Frontend**: http://localhost:3000

## 🔧 Management Commands

### Using the Service Manager (Recommended)
```cmd
manage-services.bat
```

### Manual Commands

#### Start/Stop Services (Preserve Data)
```cmd
docker-compose start    # Start stopped services
docker-compose stop     # Stop services (keep data)
docker-compose restart  # Restart services
```

#### View Logs
```cmd
docker-compose logs -f                    # All services
docker-compose logs -f userservice       # Specific service
```

#### Rebuild Single Service
```cmd
rebuild-service.bat user-service         # Using our script
docker-compose up --build userservice    # Direct command
```

#### Data Management
```cmd
docker-compose down     # Remove containers (keep data)
docker-compose down -v  # Remove containers AND data (DANGEROUS!)
```

## 🗄️ Database Setup

The application uses PostgreSQL with two databases:
- `bank_user_db` - For user and position services
- `notification_db` - For notification service

Databases are automatically created via `init.sql` script.

## 🔐 Environment Variables

Key environment variables are configured in `docker-compose.yml`:

- **Database URLs**: Point to containerized PostgreSQL
- **Eureka URL**: Points to containerized Eureka server
- **Kafka URL**: Points to containerized Kafka
- **Gateway IP**: Updated for container communication

## 🚨 Troubleshooting

### Common Issues

1. **Data Loss Prevention**
   - ✅ **SAFE**: Use `docker-compose stop` and `docker-compose start`
   - ✅ **SAFE**: Use `docker-compose down` (removes containers, keeps data)
   - ❌ **DANGEROUS**: `docker-compose down -v` (removes data volumes)
   - Our scripts now preserve your PostgreSQL data by default

2. **Build Script Stops/Fails**
   - Check Java 17 is installed: `java -version`
   - Ensure you're in the correct directory
   - Look for Maven build errors in the output
   - Try building services individually: `rebuild-service.bat user-service`

3. **Port Conflicts**
   - Stop any services running on ports 3000, 8080, 8081, 8082, 8083, 8761, 5432, 9092
   - Use `netstat -an | findstr :8080` to check port usage
   - Use `docker-compose stop` to stop conflicting services

4. **Service Not Starting**
   - Check logs: `docker-compose logs [service-name]`
   - Verify dependencies are healthy
   - Ensure sufficient Docker resources (RAM/CPU)
   - Try restarting: `docker-compose restart [service-name]`

5. **Database Connection Issues**
   - Verify PostgreSQL container is running: `docker-compose ps postgres`
   - Check database initialization logs: `docker-compose logs postgres`
   - Ensure environment variables are correct

### Debugging Commands

```cmd
# Check all container status
docker-compose ps

# Check specific service logs
docker-compose logs userservice

# Access database directly
docker exec -it postgres psql -U postgres -d bank_user_db

# Check network connectivity
docker network ls
docker network inspect mini-bank-app_bank-net
```

## 📈 Monitoring

### Service Discovery
- Eureka Dashboard: http://localhost:8761

### Database Access
- Host: localhost
- Port: 5432
- Databases: bank_user_db, notification_db
- Username: postgres
- Password: postgres

### Kafka Topics
- Access via container: `docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092`

## 🔧 Development Tips

1. **Hot Reload**: For development, you can mount volumes to enable hot reload
2. **Database Persistence**: Data is persisted in Docker volumes
3. **Service Scaling**: Use `docker-compose up --scale userservice=2` to scale services
4. **Production**: For production, consider using Docker Swarm or Kubernetes

## 📁 File Structure

```
mini-bank-app/
├── backend/
│   ├── eureka-server/Dockerfile
│   ├── gateway-service/Dockerfile
│   ├── user-service/Dockerfile
│   ├── position-service/Dockerfile
│   └── notification-service/Dockerfile
├── frontend/
│   └── bank/
│       ├── Dockerfile
│       └── nginx.conf
├── docker-compose.yml
├── init.sql
├── build-and-deploy.bat      # Full build and deploy
├── build-and-deploy.sh       # Linux/Mac version
├── quick-start.bat           # Smart startup
├── manage-services.bat       # Interactive service manager
├── rebuild-service.bat       # Single service rebuild
├── .dockerignore
└── DOCKER_SETUP_GUIDE.md     # This guide
```

## 🎯 Next Steps

1. **Configure SSL**: Add HTTPS support for production
2. **Add Health Checks**: Implement comprehensive health checks
3. **Monitoring**: Add logging and monitoring solutions
4. **CI/CD**: Set up automated builds and deployments
5. **Security**: Review and harden security configurations

---

Need help? Check the logs and ensure all prerequisites are installed! 