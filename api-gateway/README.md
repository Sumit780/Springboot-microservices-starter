# API Gateway Service

## Overview

The API Gateway is a Spring Cloud Gateway that acts as the single entry point for all client requests. It provides intelligent routing, load balancing, and service discovery integration.

## Service Details

- **Module Name**: api-gateway
- **Port**: 8580
- **Service ID**: api-gateway
- **Framework**: Spring Boot 4.0.3 with Spring Cloud 2025.1.0

## Features

✅ **Load Balancing**: Client-side load balancing using Ribbon  
✅ **Service Discovery**: Automatic integration with Eureka  
✅ **Path-based Routing**: Routes requests based on URL paths  
✅ **Health Checks**: Integrated with Eureka for service health monitoring  

## Architecture

```
Client Request → API Gateway (8580) → Service Discovery → Target Service
                     |
                     └─→ Load Balancer → Eureka Registry
```

## Configuration

**File**: `src/main/resources/application.yaml`

```yaml
server:
  port: 8580

spring:
  application:
    name: api-gateway

  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://user-service          # lb:// enables load balancing
          predicates:
            - path=/users/**              # Routes /users/* paths

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

## How It Works

1. **Request arrives** at `http://localhost:8580/users/1`
2. **Gateway evaluates** the path predicate `/users/**`
3. **Matches route**: `user-service`
4. **Queries Eureka**: Looks up healthy instances of `user-service`
5. **Forwards request** to available instance (8581)
6. **Returns response** to client

## Routing Rules

| Request Path | Destination | Service Port |
|-------------|-------------|------------|
| `/users/*` | user-service | 8581 |

## Adding New Routes

To route to additional services, add new route configurations:

```yaml
spring:
  cloud:
    gateway:
      routes:
        # Existing route
        - id: user-service
          uri: lb://user-service
          predicates:
            - path=/users/**

        # New route example
        - id: order-service
          uri: lb://order-service
          predicates:
            - path=/orders/**

        # Another example with multiple predicates
        - id: product-service
          uri: lb://product-service
          predicates:
            - path=/products/**
            - method=GET
```

## Dependencies

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway-server-webmvc</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

## Running the Service

```bash
# Navigate to api-gateway directory
cd api-gateway

# Build and run
mvn spring-boot:run

# Alternative: Build and run JAR
mvn clean package
java -jar target/api-gateway-0.0.1-SNAPSHOT.jar
```

## Health Check

```bash
# Check if gateway is running
curl http://localhost:8580/actuator/health

# Response
{
  "status": "UP"
}
```

## Monitoring

### Service Discovery Status

```
Eureka Dashboard: http://localhost:8761
```

The API Gateway will appear in the Eureka dashboard with:
- **Application**: `api-gateway`
- **Status**: UP
- **Instances**: Shows current running instances

### Gateway Routes Status

```bash
curl http://localhost:8580/actuator/gateway/routes

# Response shows all configured routes with predicates
```

## Common Issues

### Issue: Service route not found

**Symptom**: 503 Service Unavailable

**Solution**:
1. Verify the service is registered in Eureka: `http://localhost:8761`
2. Check service name matches exactly (case-sensitive)
3. Ensure target service is running

### Issue: Gateway not communicating with Eureka

**Symptom**: All routes return 503

**Solution**:
1. Verify Eureka server is running on port 8761
2. Check `defaultZone` URL in configuration
3. Review gateway logs for connection errors

## Enhancement Ideas

- **Add filters** for authentication, logging, rate limiting
- **Implement circuit breakers** for resilience
- **Configure timeouts** for slow backends
- **Add request/response interceptors**
- **Enable CORS** for cross-origin requests

## Related Services

- **Service Registry**: Provides service discovery
- **User Service**: Backend service for user operations

## Resources

- [Spring Cloud Gateway Documentation](https://spring.io/projects/spring-cloud-gateway)
- [Netflix Eureka Client Documentation](https://cloud.spring.io/spring-cloud-netflix/)
