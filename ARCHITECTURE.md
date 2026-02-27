# Architecture & API Reference

## System Architecture

### High-Level Overview

```
┌──────────────────────────────────────────────────────────────┐
│                     CLIENT APPLICATIONS                      │
│              (Web, Mobile, Desktop, etc.)                    │
└──────────────────────────┬───────────────────────────────────┘
                           │
                           ▼
        ┌──────────────────────────────────┐
        │       API GATEWAY                │
        │   Spring Cloud Gateway           │
        │   Port: 8580                     │
        │                                  │
        │  Routes:                         │
        │  /users/** → user-service        │
        └────────────┬─────────────────────┘
                     │
        ┌────────────┴──────────────────────┐
        │                                   │
        ▼                                   ▼
┌──────────────────┐               ┌──────────────────┐
│  USER SERVICE    │               │  (Future Services)│
│  Spring Boot     │               │                  │
│  Port: 8581      │               │  order-service   │
│                  │               │  product-service │
│ ┌──────────────┐ │               │  payment-service │
│ │ Controllers  │ │               │  etc.            │
│ ├──────────────┤ │               └──────────────────┘
│ │ Repositories │ │
│ ├──────────────┤ │
│ │ Entities     │ │
│ └──────────────┘ │
│        ▼         │
│ ┌──────────────┐ │
│ │ H2 Database  │ │
│ │ (In-Memory)  │ │
│ └──────────────┘ │
└──────────────────┘
        ▲
        │
┌───────┴──────────────────────────────┐
│    SERVICE REGISTRY (EUREKA)         │
│    Port: 8761                        │
│                                      │
│ Registered Services:                 │
│ ├─ user-service (UP)                │
│ ├─ api-gateway (UP)                 │
│ └─ [new services auto-register]     │
└──────────────────────────────────────┘
```

## Data Flow

### Request Flow: Create User

```
1. Client sends POST request
   └─ Destination: http://localhost:8580/users
   └─ Body: {"name": "John Doe"}

2. API Gateway receives request
   └─ Evaluates route predicates
   └─ Matches: /users/** → user-service
   └─ Queries Service Registry (Eureka)

3. Service Registry returns
   └─ user-service instance: http://localhost:8581

4. API Gateway forwards request
   └─ POST http://localhost:8581/users
   └─ Body: {"name": "John Doe"}

5. User Service receives request
   └─ UserController processes request
   └─ Saves user to H2 database
   └─ Returns: {"id": 1, "name": "John Doe"}

6. API Gateway returns response to client
   └─ Response: {"id": 1, "name": "John Doe"}
   └─ Status: 200 OK
```

### Service Registration Flow

```
1. User Service starts
   └─ @EnableDiscoveryClient annotation activated
   └─ Reads Eureka server URL from config

2. Service connects to Eureka
   └─ Sends registration request
   └─ Provides service metadata:
      - Service name: user-service
      - Instance ID: unique identifier
      - Port: 8581
      - Status: UP
      - Health endpoint

3. Eureka accepts registration
   └─ Stores service information
   └─ Displays on dashboard

4. Service sends heartbeats
   └─ Every 30 seconds (default)
   └─ Confirms service is healthy

5. Other services can discover
   └─ API Gateway queries Eureka
   └─ Finds all instances of user-service
   └─ Routes requests using load balancer
```

## Component Details

### 1. API Gateway Service

**Purpose**: Single entry point for all client requests

**Technology Stack**:
- Spring Cloud Gateway
- Netflix Eureka Client
- Spring WebMVC

**Responsibilities**:
- Route requests to appropriate services
- Load balance across service instances
- Discover services dynamically
- Health checks via heartbeats

**Configuration**:
- Listens on port 8580
- Routes /users/** to user-service
- Uses load-balanced URI: lb://user-service

### 2. Service Registry (Eureka)

**Purpose**: Service discovery and registration

**Technology Stack**:
- Spring Cloud Netflix Eureka Server
- Spring Boot

**Responsibilities**:
- Maintain registry of all microservices
- Track service health
- Provide service lookup functionality
- Display dashboard UI

**Configuration**:
- Listens on port 8761
- Web dashboard: http://localhost:8761
- Does not register itself
- Stores all service metadata in memory

### 3. User Service

**Purpose**: Manage user data and provide user-related APIs

**Technology Stack**:
- Spring Boot
- Spring Data JPA
- Hibernate ORM
- H2 Database
- Netflix Eureka Client

**Responsibilities**:
- Create users
- Retrieve user information
- Persist user data
- Register with Service Registry

**Configuration**:
- Listens on port 8581
- H2 in-memory database
- Hibernate auto-creates tables
- Registers as "user-service" with Eureka

## API Reference

### Base URLs

| Environment | URL |
|-------------|-----|
| Development (Direct) | http://localhost:8581 |
| Production (Via Gateway) | http://localhost:8580 |

### User Endpoints

#### Create User

```
POST /users
Content-Type: application/json

Request Body:
{
  "name": "string"
}

Response (201):
{
  "id": number,
  "name": "string"
}

Example:
curl -X POST http://localhost:8580/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Alice Johnson"}'
```

#### Get User by ID

```
GET /users/{id}

Response (200):
{
  "id": number,
  "name": "string"
}

Response (404):
null

Example:
curl http://localhost:8580/users/1
```

### Status Codes

| Code | Meaning | Scenario |
|------|---------|----------|
| 200 | OK | Successful GET request |
| 201 | Created | Successful POST request |
| 400 | Bad Request | Invalid JSON or missing fields |
| 404 | Not Found | User ID doesn't exist |
| 500 | Server Error | Unexpected server error |
| 503 | Service Unavailable | Service not registered in Eureka |

## Environment Configurations

### Development

```yaml
# Service Registry
server.port: 8761
eureka.client.register-with-eureka: false

# User Service
server.port: 8581
spring.datasource.url: jdbc:h2:mem:testdb
eureka.client.service-url.defaultZone: http://localhost:8761/eureka/

# API Gateway
server.port: 8580
spring.cloud.gateway.routes[0].uri: lb://user-service
eureka.client.service-url.defaultZone: http://localhost:8761/eureka/
```

### Production Recommendations

```yaml
# Service Registry (High Availability)
server.port: 8761
eureka.server.enable-self-preservation: true
eureka.instance.lease-renewal-interval-in-seconds: 30

# User Service (Persistent Database)
server.port: 8581
spring.datasource.url: jdbc:postgresql://prod-db:5432/users
eureka.client.service-url.defaultZone: http://eureka1:8761/eureka/,http://eureka2:8761/eureka/

# API Gateway
server.port: 8080
spring.cloud.gateway.routes[0].uri: lb://user-service
eureka.client.service-url.defaultZone: http://eureka1:8761/eureka/,http://eureka2:8761/eureka/
```

## Database Schema

### Users Table

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255)
);

-- Example Data
INSERT INTO users (name) VALUES ('John Doe');
INSERT INTO users (name) VALUES ('Jane Smith');

-- Query
SELECT * FROM users;
```

## Service Communication Patterns

### Synchronous (REST) - Current Implementation

```
Client → API Gateway → User Service → Database
  ↓        ↓            ↓              ↓
 HTTP    Routes      Processes     Returns
                     Request       Data
```

**Characteristics**:
- Request-response style
- Immediate response expected
- Simple to implement
- Tight coupling possible

### Future: Asynchronous (Message Queue)

```
Client → API Gateway → Message Queue → User Service → Database
  ↓                      ↓                ↓
 HTTP                  Async           Process
                     Messaging        Later
```

**When to use**:
- Long-running operations
- Decoupled services
- High throughput needed

## Deployment Considerations

### Docker Containerization

```dockerfile
# Example Dockerfile for User Service
FROM openjdk:17-slim
WORKDIR /app
COPY target/user-service-*.jar app.jar
EXPOSE 8581
ENTRYPOINT ["java","-jar","app.jar"]
```

### Kubernetes Deployment

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: user-service
  template:
    metadata:
      labels:
        app: user-service
    spec:
      containers:
      - name: user-service
        image: user-service:latest
        ports:
        - containerPort: 8581
```

## Monitoring and Observability

### Health Endpoints

```bash
# Service health
curl http://localhost:8581/actuator/health

# Gateway metrics
curl http://localhost:8580/actuator/metrics

# Registry status
curl http://localhost:8761/eureka/apps
```

### Key Metrics to Monitor

| Metric | Purpose | Tool |
|--------|---------|------|
| Response Time | API performance | Spring Actuator |
| Error Rate | Service reliability | Logs |
| Instance Count | Service availability | Eureka Dashboard |
| Database Connections | Resource usage | Spring Actuator |
| Heap Memory | JVM health | JConsole |

## Troubleshooting Decision Tree

```
Issue: Cannot reach API Gateway
├─ Check: Is API Gateway running? (port 8580)
├─ Check: Is Service Registry running? (port 8761)
└─ Action: Start both services

Issue: Routes return 503 Service Unavailable
├─ Check: Is User Service running? (port 8581)
├─ Check: Is service registered in Eureka?
└─ Action: Start User Service

Issue: Services not in Eureka Registry
├─ Check: Is Eureka server running?
├─ Check: Service config has correct defaultZone?
└─ Action: Restart service with correct config

Issue: Database errors
├─ Check: Is H2 running? (in-memory)
├─ Check: Spring Boot logs for SQL errors
└─ Action: Check application.yaml database config
```

## Performance Optimization Tips

1. **Caching**: Add Redis for frequently accessed users
2. **Indexing**: Add database indexes on user IDs
3. **Connection Pooling**: Configure HikariCP
4. **Async Processing**: Use Spring async for slow operations
5. **Load Balancing**: Deploy multiple instances behind load balancer
6. **Circuit Breaker**: Implement Resilience4j for fault tolerance

## Security Considerations

Current implementation is for development. For production:

1. **Add Authentication**: JWT tokens or OAuth2
2. **Add Authorization**: Role-based access control
3. **Use HTTPS**: Enable SSL/TLS
4. **Input Validation**: Validate all user inputs
5. **SQL Injection Prevention**: Use parameterized queries (JPA does this)
6. **Rate Limiting**: Implement request throttling
7. **API Key Management**: Secure API key storage
8. **CORS Configuration**: Configure allowed origins

Example: Add Spring Security

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```
