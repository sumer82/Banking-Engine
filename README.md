# 🏦 Mini Bank Microservices Application

![Mini Bank Architecture](https://img.shields.io/badge/Architecture-Microservices-blue)
![Spring Boot](https://img.shields.io/badge/Backend-Spring%20Boot-green)
![React](https://img.shields.io/badge/Frontend-React-cyan)
![Apache Kafka](https://img.shields.io/badge/Messaging-Kafka-black)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-blue)

A modern, full-stack enterprise retail banking application built using a microservices architecture. Features include high-concurrency transactions with pessimistic/optimistic locking, Resilence4j for circuit breaking, Kafka-based audit logging, and a premium React-based frontend.

## 🏗️ Architecture Overview

The system is composed of several decoupled and horizontally scalable services communicating through a central Gateway. It leverages Eureka for service discovery and Spring Cloud Config Server for dynamic configuration management.

### 🔌 Backend Services
- **Eureka Server** (Port `8761`): Service registry for dynamic discovery.
- **Config Server** (Port `8888`): Centralized configuration management.
- **Gateway Service** (Port `8080`): API Gateway serving as a centralized entry point handling routing, CORS, and JWT authentication.
- **User Service** (Port `8081`): Manages user identity, registration, JWT generation, and KYC details.
- **Position Service** (Port `8082`): Core banking ledger. Manages accounts, balances, loans, EMI, and real-time transaction processing.
- **Notification Service** (Port `8083`): Asynchronous processing of emails and SMS alerts via Kafka integration.

### 💻 Frontend Application
- **Mini Bank Portal** (Port `3000`): A responsive, state-of-the-art React dashboard implementing a "Precision Architect" premium design system with real-time balance and transaction updates.

### 🛠️ Infrastructure Core
- **PostgreSQL**: Primary relational data store isolating schemas/databases per microservice.
- **Apache Kafka / Zookeeper**: Event stream processing for audit logging and decoupled notifications.

---

## 🚀 Getting Started

### Prerequisites
- **Java 17+**
- **Node.js 18+**
- **Docker & Docker Compose**

### 🔐 Security & Configuration Setup

To ensure security, this application strictly avoids hardcoded credentials. It relies on a local `.env` file for configurations.

1. Create a copy of the template file in the root directory:
   ```bash
   cp .env.example .env
   ```
2. Populate the `.env` file with your secure values (Database passwords, API keys, JWT secrets).

> [!WARNING]
> Do **NOT** commit `.env` into source control. It is explicitly ignored in `.gitignore`.

### ⚡ Quick Start with Docker (Recommended)

You can launch the entire stack (Databases, Kafka, Microservices, and Frontend) using Docker.

**Option 1: Using provided scripts (Windows)**
```cmd
quick-start.bat
```
*(For interactive management, use `manage-services.bat`)*

**Option 2: Using Docker Compose directly**
```bash
docker-compose up --build -d
```

### 🛑 Managing Data Persistence
- Use `docker-compose stop` to stop services without removing containers.
- Use `docker-compose down` to tear down containers but **preserve database data**.
- Use `docker-compose down -v` to destroy the environment, including the database volumes.

---

## 📁 Project Structure

```text
mini-bank-app/
├── backend/
│   ├── config-server/        # Spring Cloud Config Server
│   ├── eureka-server/        # Service Discovery
│   ├── gateway-service/      # API Gateway
│   ├── notification-service/ # Kafka Consumer & Email Sender
│   ├── position-service/     # Core Banking Ledger
│   └── user-service/         # Authentication & Identity
├── frontend/
│   └── bank/                 # React Application UI
├── docker-compose.yml        # Docker orchestration file
├── .env.example              # Example of required environment variables
└── init.sql                  # PostgreSQL initialization script
```

## 📝 License
This project is for educational and portfolio demonstration purposes. All rights reserved.