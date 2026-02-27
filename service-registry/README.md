# Service Registry (Eureka Server)

## Overview

The Service Registry is a Netflix Eureka server that enables automatic service registration and discovery. All microservices register themselves with this registry, enabling dynamic load balancing and fault tolerance.

## Service Details

- **Module Name**: service-registry
- **Port**: 8761
- **Type**: Eureka Server (Service Discovery)
- **Framework**: Spring Boot 4.0.3 with Spring Cloud 2025.1.0

## Features

✅ **Service Registration**: Microservices self-register with health information  
✅ **Service Discovery**: Query and locate services dynamically  
✅ **Health Monitoring**: Continuous health checks of registered services  
✅ **Dashboard UI**: Visual interface for viewing all registered services  
✅ **Load Balancing Ready**: Provides endpoint information for load balancing  

## Architecture

```
┌─────────────────────────────────────────────┐
│     Service Registry (Eureka Server)        │
│             Port: 8761                      │
│  ┌───────────────────────────────────────┐  │
│  │  Service A Instance 1 (Port: 8581)    │  │
│  │  Service A Instance 2 (Port: 8582)    │  │
│  │  Service B Instance 1 (Port: 9001)    │  │
│  │  Service C Instance 1 (Port: 9002)    │  │
│  └───────────────────────────────────────┘  │
└─────────────────────────────────────────────┘
         ▲
         │ Registers
         │
    ┌────┴─────┐
    │           │
Service A    Service B    Service C
(Client)     (Client)     (Client)
```

## Configuration

**File**: `src/main/resources/application.yaml`

```yaml
server:
  port: 8761

eureka:
  client:
    register-with-eureka: false    # Eureka server doesn't register itself
    fetch-registry: false          # Eureka server doesn't fetch registry
```

### Configuration Explained

| Property | Value | Reason |
|----------|-------|--------|
| `server.port` | 8761 | Standard Eureka server port |
| `register-with-eureka` | false | Registry server itself doesn't need to register |
| `fetch-registry` | false | Registry server doesn't fetch other services |

## Running the Service

### Start the Service Registry

```bash
# Navigate to service-registry directory
cd service-registry

# Build and run
mvn spring-boot:run

# Alternative: Build and run JAR
mvn clean package
java -jar target/service-registry-0.0.1-SNAPSHOT.jar
```

### Expected Output

```
Started ServiceRegistryApplication in 2.345 seconds
Tomcat started on port(s): 8761 (http)
Eureka Server initialized
```

## Accessing the Dashboard

**URL**: http://localhost:8761

### Dashboard Overview

The Eureka dashboard displays:

- **System Status**: Server uptime and current time
- **DS Replicas**: Replicated Eureka servers (if clustered)
- **Instances Currently Registered**: List of all registered services with:
  - Application name
  - Instance count
  - Status (UP, DOWN, etc.)
  - Last heartbeat and other metrics

### Dashboard Example

```
Application     | Instances | Status | Host:Port
─────────────────────────────────────────────────
user-service    | 1         | UP     | 127.0.0.1:8581
api-gateway     | 1         | UP     | 127.0.0.1:8580
```

## How Services Register

Services use the Eureka client to automatically register themselves:

**Configuration in microservices** (`application.yaml`):

```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/

spring:
  application:
    name: service-name  # Used as service ID in registry
```

### Registration Flow

1. **Service starts** with Eureka client configuration
2. **Client sends registration request** to Service Registry
3. **Registry accepts registration** and stores service metadata
4. **Service sends heartbeats** every 30 seconds (configurable)
5. **Registry marks as UP** if heartbeats received regularly
6. **Registry marks as DOWN** if heartbeats stop for ~90 seconds

## REST API Endpoints

### Query Services

```bash
# Get all registered services
curl http://localhost:8761/eureka/apps

# Get specific service details
curl http://localhost:8761/eureka/apps/user-service

# Get specific instance
curl http://localhost:8761/eureka/apps/user-service/user-service-instance-id
```

### Service Registration

```bash
# Manual registration (usually automatic)
curl -X POST http://localhost:8761/eureka/apps/SERVICE_NAME \
  -H "Content-Type: application/json" \
  -d '{
    "instance": {
      "hostName": "localhost",
      "app": "SERVICE_NAME",
      "instanceId": "localhost:service-name:8080",
      "ipAddr": "127.0.0.1",
      "port": {
        "$": 8080,
        "@enabled": "true"
      },
      "status": "UP"
    }
  }'
```

## Dependencies

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
</dependency>
```

## Application Code

**File**: `src/main/java/com/example/microservice/serviceregistry/ServiceRegistryApplication.java`

```java
@SpringBootApplication
@EnableEurekaServer
public class ServiceRegistryApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServiceRegistryApplication.class, args);
    }
}
```

**Key Annotation**: `@EnableEurekaServer` - Enables Eureka server functionality

## Monitoring

### Health Check

```bash
curl http://localhost:8761/health

# Response
{
  "status": "UP"
}
```

### Metrics

```bash
curl http://localhost:8761/metrics
```

## Common Issues and Solutions

### Issue: Services showing as DOWN in Eureka

**Cause**: Service failed to register or stopped sending heartbeats

**Solution**:
1. Verify service is running
2. Check `eureka.client.service-url.defaultZone` in service config
3. Review service logs for registration errors
4. Restart the service

### Issue: Eureka dashboard shows no instances

**Cause**: Services haven't started yet

**Solution**:
1. Wait 30-60 seconds for heartbeats
2. Verify services have Eureka client dependency
3. Check `spring.application.name` is set
4. Review service logs for Eureka connection errors

### Issue: Services deregister after restart

**Cause**: Normal behavior - Eureka removes DOWN instances after timeout

**Solution**: 
1. Increase heartbeat interval if needed
2. Use graceful shutdown
3. Implement proper health checks

## Eureka Configuration Options

For advanced configurations, add to Service Registry's `application.yaml`:

```yaml
eureka:
  instance:
    lease-renewal-interval-in-seconds: 30      # Heartbeat interval
    lease-expiration-duration-in-seconds: 90   # Timeout before removal
  server:
    enable-self-preservation: true              # Protect against false positives
    eviction-interval-timer-in-ms: 60000       # Cleanup interval
```

## Best Practices

1. **Always start Service Registry first**: Before any microservices
2. **Use meaningful service names**: Matches business capabilities
3. **Monitor registration**: Check dashboard regularly
4. **Configure health checks**: Ensure accurate UP/DOWN status
5. **Implement graceful shutdown**: Proper deregistration

## Related Services

- **API Gateway**: Uses this registry for service discovery
- **User Service**: Registers with this registry
- **All Microservices**: Must register here for discovery

## Scaling and HA

### High Availability Setup

For production, deploy multiple Eureka servers:

```yaml
eureka:
  client:
    service-url:
      defaultZone: http://eureka1:8761/eureka/,http://eureka2:8761/eureka/
```

### Peer Awareness

Eureka servers replicate to each other for resilience:

```yaml
eureka:
  server:
    peer-node-read-timeout-ms: 1000
    peer-eureka-nodes-update-interval-ms: 600000
```

## Troubleshooting Commands

```bash
# Check if registry is running
lsof -i :8761

# Kill process using port
kill -9 <PID>

# View registry logs
tail -f logs/spring.log

# Test Eureka connectivity from service
curl -X GET http://localhost:8761/eureka/apps
```

## Resources

- [Spring Cloud Eureka Documentation](https://cloud.spring.io/spring-cloud-netflix/reference/html/)
- [Netflix Eureka Wiki](https://github.com/Netflix/eureka/wiki)
- [Spring Boot Eureka Server Guide](https://spring.io/guides/gs/service-registration-and-discovery/)
