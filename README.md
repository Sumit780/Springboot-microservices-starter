# Microservices Architecture

A Spring Boot microservices application demonstrating a distributed system with service discovery and API gateway patterns.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Services](#services)
  - [Service Registry](#service-registry)
  - [User Service](#user-service)
  - [API Gateway](#api-gateway)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Configuration](#configuration)
- [Technology Stack](#technology-stack)

## Overview

This microservices project implements a scalable, distributed architecture using Spring Cloud and Netflix Eureka for service discovery. The system includes:

- **Service Registry**: Eureka server for service registration and discovery
- **User Service**: REST API for user management with persistent storage
- **API Gateway**: Spring Cloud Gateway for routing and load balancing

## Architecture

```
┌─────────────────────────────────────────┐
│         Client Applications             │
└──────────────────┬──────────────────────┘
                   │
                   ▼
        ┌──────────────────────┐
        │   API Gateway        │
        │   (Port: 8580)       │
        └──────────┬───────────┘
                   │
        ┌──────────┴──────────────┐
        │                         │
        ▼                         ▼
┌──────────────────┐    ┌──────────────────┐
│  User Service    │    │ Other Services   │
│  (Port: 8581)    │    │ (Future)         │
└────────┬─────────┘    └──────────────────┘
         │
         ▼
┌──────────────────┐
│  Service Registry│
│  (Port: 8761)    │
│  (Eureka Server) │
└──────────────────┘
```

All microservices register with the Service Registry, which enables automatic service discovery and dynamic load balancing through the API Gateway.

## Services

### Service Registry

**Purpose**: Centralized service discovery and registration using Netflix Eureka.

**Location**: `/service-registry`

**Port**: `8761`

**Key Features**:
- Acts as a registry for all microservices
- Enables dynamic service discovery
- Provides health monitoring of registered services
- Accessible via: `http://localhost:8761`

**Configuration** ([application.yaml](service-registry/src/main/resources/application.yaml)):
```yaml
server:
  port: 8761
eureka:
  client:
    register-with-eureka: false      # Registry server doesn't register itself
    fetch-registry: false             # Registry server doesn't fetch registry
```

---

### User Service

**Purpose**: Manages user data with REST API endpoints.

**Location**: `/user-service`

**Port**: `8581`

**Key Features**:
- Create new users
- Retrieve user information by ID
- H2 in-memory database for quick development
- Automatic service registration with Eureka
- JPA/Hibernate for ORM

**Database**:
- **Type**: H2 (In-memory)
- **DDL Strategy**: Auto-update
- **Console**: Accessible at `http://localhost:8581/h2-console`

**Models**:
- **Users Entity**: Represents a user with `id` and `name` fields

**Configuration** ([application.yaml](user-service/src/main/resources/application.yaml)):
```yaml
server:
  port: 8581
spring:
  application:
    name: user-service
  datasource:
    url: jdbc:h2:mem:testdb
  jpa:
    hibernate:
      ddl-auto: update
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

---

### API Gateway

**Purpose**: Single entry point for all client requests with routing and load balancing.

**Location**: `/api-gateway`

**Port**: `8580`

**Key Features**:
- Routes requests to appropriate microservices
- Load balancing using client-side load balancer
- Service discovery integration with Eureka
- Handles path-based routing

**Routes**:
- `/users/**` → Routes to User Service (lb://user-service)

**Configuration** ([application.yaml](api-gateway/src/main/resources/application.yaml)):
```yaml
server:
  port: 8580
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://user-service
          predicates:
            - path=/users/**
```

---

## Prerequisites

- **Java**: JDK 17 or higher
- **Maven**: 3.8.0 or higher
- **Git**: For version control

## Getting Started

### 1. Clone or Navigate to Project

```bash
cd microservice
```

### 2. Start Services in Order

#### Step 1: Start Service Registry (Eureka Server)

```bash
cd service-registry
mvn spring-boot:run
```

Wait for the message: `Tomcat started on port(s): 8761`

Verify: Open `http://localhost:8761` in your browser

#### Step 2: Start User Service

Open a new terminal:

```bash
cd user-service
mvn spring-boot:run
```

Wait for the message: `Tomcat started on port(s): 8581`

Verify: Check `http://localhost:8761` to see "user-service" registered

#### Step 3: Start API Gateway

Open another new terminal:

```bash
cd api-gateway
mvn spring-boot:run
```

Wait for the message: `Tomcat started on port(s): 8580`

Verify: Check `http://localhost:8761` to see "api-gateway" registered

### 3. Verify All Services

Visit the Eureka Dashboard: `http://localhost:8761`

You should see:
- `api-gateway` (Port: 8580)
- `user-service` (Port: 8581)

## API Endpoints

### User Service Direct Access

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `http://localhost:8581/users` | Create a new user |
| GET | `http://localhost:8581/users/{id}` | Retrieve user by ID |

### API Gateway Access (Recommended)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `http://localhost:8580/users` | Create a new user |
| GET | `http://localhost:8580/users/{id}` | Retrieve user by ID |

### Request/Response Examples

#### Create User

**Request**:
```bash
curl -X POST http://localhost:8580/users \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe"}'
```

**Response**:
```json
{
  "id": 1,
  "name": "John Doe"
}
```

#### Get User

**Request**:
```bash
curl http://localhost:8580/users/1
```

**Response**:
```json
{
  "id": 1,
  "name": "John Doe"
}
```

## Configuration

### Service Names

Services are identified by their `spring.application.name` properties:

- **API Gateway**: `api-gateway`
- **User Service**: `user-service`
- **Service Registry**: (No registration needed)

### Port Configuration

- Service Registry: `8761`
- User Service: `8581`
- API Gateway: `8580`

### Database Persistence

The User Service uses H2 in-memory database. To persist data across restarts:

**Update** `user-service/src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/testdb
    driverClassName: org.h2.Driver
```

### Adding New Routes to Gateway

Edit `api-gateway/src/main/resources/application.yaml`:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: service-name
          uri: lb://service-name
          predicates:
            - path=/service-path/**
```

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | Spring Boot | 4.0.3 |
| Cloud | Spring Cloud | 2025.1.0 |
| Service Discovery | Netflix Eureka | (Spring Cloud) |
| Gateway | Spring Cloud Gateway | (Spring Cloud) |
| Database | H2 | (In-memory) |
| ORM | Spring Data JPA | (Spring Boot) |
| Language | Java | 17 |
| Build Tool | Maven | 3.8+ |

## Project Structure

```
microservice/
├── api-gateway/               # API Gateway service
│   ├── src/main/java/        # Gateway application code
│   ├── src/main/resources/   # Configuration files
│   └── pom.xml
├── service-registry/          # Eureka Service Registry
│   ├── src/main/java/        # Registry application code
│   ├── src/main/resources/   # Configuration files
│   └── pom.xml
├── user-service/             # User management service
│   ├── src/main/java/        # Service code (Controllers, Entities, Repositories)
│   ├── src/main/resources/   # Configuration & H2 Console
│   └── pom.xml
└── README.md                 # This file
```

## Troubleshooting

### Service Registry not accessible

**Problem**: Cannot connect to `http://localhost:8761`

**Solution**: 
- Ensure Service Registry is running
- Check port 8761 is not in use: `lsof -i :8761`
- Restart the service

### Microservices not appearing in Eureka

**Problem**: Services not showing in Service Registry dashboard

**Solution**:
- Verify `eureka.client.service-url.defaultZone` is set correctly
- Check service logs for connection errors
- Ensure Service Registry is running first

### Port already in use

**Problem**: `Address already in use: bind`

**Solution**:
```bash
# Find process using port (e.g., 8580)
lsof -i :8580

# Kill the process
kill -9 <PID>
```

## Next Steps

1. **Add Database Persistence**: Replace H2 with PostgreSQL or MySQL
2. **Implement Authentication**: Add Spring Security for OAuth2/JWT
3. **Add More Services**: Create additional microservices (Order Service, Product Service, etc.)
4. **Circuit Breaker**: Implement Hystrix/Resilience4j for fault tolerance
5. **Monitoring**: Add Spring Boot Actuator and Micrometer for observability
6. **Logging**: Centralize logs with ELK stack or similar

## Support

For issues or questions, refer to:
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Netflix Eureka Documentation](https://github.com/Netflix/eureka/wiki)
