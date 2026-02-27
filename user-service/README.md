# User Service

## Overview

The User Service is a microservice that manages user data. It provides REST API endpoints for creating and retrieving user information. The service uses Spring Data JPA with H2 database and automatically registers with the Eureka Service Registry for service discovery.

## Service Details

- **Module Name**: user-service
- **Port**: 8581
- **Service ID**: user-service
- **Database**: H2 (In-memory, development-friendly)
- **Framework**: Spring Boot 4.0.3 with Spring Cloud 2025.1.0

## Features

✅ **User Management**: Create and retrieve users  
✅ **REST API**: Standard HTTP endpoints for CRUD operations  
✅ **Service Discovery**: Automatically registers with Eureka  
✅ **JPA/Hibernate ORM**: Object-relational mapping  
✅ **H2 Database**: In-memory database for quick development  
✅ **Database Console**: H2 web console for database inspection  

## Architecture

```
Client Request (via API Gateway)
        ↓
  User Controller (REST)
        ↓
  User Repository (JPA)
        ↓
  Hibernate ORM
        ↓
   H2 Database (In-memory)
```

## Configuration

**File**: `src/main/resources/application.yaml`

```yaml
server:
  port: 8581

spring:
  application:
    name: user-service

  datasource:
    url: jdbc:h2:mem:testdb        # In-memory database
    driverClassName: org.h2.Driver
    username: sa
    password:                      # Empty password

  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: update            # Auto-create/update tables

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

### Configuration Explained

| Property | Value | Purpose |
|----------|-------|---------|
| `server.port` | 8581 | Service runs on this port |
| `spring.application.name` | user-service | Service ID in Eureka |
| `datasource.url` | jdbc:h2:mem:testdb | In-memory H2 database |
| `hibernate.ddl-auto` | update | Auto-create and update tables |
| `eureka.client.service-url` | localhost:8761 | Service Registry address |

## Data Models

### Users Entity

**File**: `src/main/java/com/microservice/user_service/Users.java`

```java
@Entity
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;              // Auto-generated primary key
    
    private String name;          // User's name
    
    // Getters and setters...
}
```

**Database Mapping**:
- **Table Name**: `users` (auto-generated from class name)
- **Columns**:
  - `id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
  - `name` (VARCHAR)

## REST API Endpoints

### Create User

**Endpoint**: `POST /users`

**URL**: `http://localhost:8580/users` (via API Gateway)

**Request Headers**:
```
Content-Type: application/json
```

**Request Body**:
```json
{
  "name": "John Doe"
}
```

**Response** (201 Created):
```json
{
  "id": 1,
  "name": "John Doe"
}
```

**cURL Example**:
```bash
curl -X POST http://localhost:8580/users \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe"}'
```

### Get User by ID

**Endpoint**: `GET /users/{id}`

**URL**: `http://localhost:8580/users/1` (via API Gateway)

**Response** (200 OK):
```json
{
  "id": 1,
  "name": "John Doe"
}
```

**Not Found Response** (404 equivalent - returns null):
```
null
```

**cURL Example**:
```bash
curl http://localhost:8580/users/1
```

## Source Code

### UserController

**File**: `src/main/java/com/microservice/user_service/UserController.java`

```java
@RestController
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private UserRepository userRepository;
    
    @PostMapping
    public Users createUser(@RequestBody Users user) {
        return userRepository.save(user);
    }
    
    @GetMapping("/{id}")
    public Users getUser(@PathVariable Long id) {
        return userRepository.findById(id).orElse(null);
    }
}
```

**Key Annotations**:
- `@RestController`: Marks class as REST controller with JSON responses
- `@RequestMapping("/users")`: Base path for all endpoints
- `@PostMapping`: HTTP POST method handler
- `@GetMapping`: HTTP GET method handler
- `@PathVariable`: Extract parameter from URL path

### UserRepository

**File**: `src/main/java/com/microservice/user_service/UserRepository.java`

The repository is a Spring Data JPA interface providing CRUD operations:

```java
public interface UserRepository extends JpaRepository<Users, Long> {
    // Inherited methods from JpaRepository:
    // - save(Users)
    // - findById(Long)
    // - findAll()
    // - delete(Users)
    // - deleteById(Long)
}
```

### UserServiceApplication

**File**: `src/main/java/com/microservice/user_service/UserServiceApplication.java`

```java
@SpringBootApplication
@EnableDiscoveryClient
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
```

**Key Annotation**: `@EnableDiscoveryClient` - Enables Eureka service discovery

## Running the Service

### Prerequisites

1. Service Registry must be running on port 8761
2. Java 17+ installed
3. Maven 3.8+ installed

### Start the Service

```bash
# Navigate to user-service directory
cd user-service

# Build and run
mvn spring-boot:run

# Alternative: Build and run JAR
mvn clean package
java -jar target/user-service-0.0.1-SNAPSHOT.jar
```

### Expected Output

```
Started UserServiceApplication in 2.345 seconds
Tomcat started on port(s): 8581 (http)
Registering application USER-SERVICE with eureka with initial status UP
```

## Database Management

### H2 Console

Access the H2 database console:

**URL**: `http://localhost:8581/h2-console`

**Connection Details**:
- **Driver Class**: org.h2.Driver
- **JDBC URL**: jdbc:h2:mem:testdb
- **User Name**: sa
- **Password**: (empty)

### Common H2 Console Queries

```sql
-- View all users
SELECT * FROM users;

-- Count users
SELECT COUNT(*) FROM users;

-- View table structure
DESCRIBE users;
```

## Dependencies

**File**: `pom.xml`

```xml
<!-- Spring Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- Web MVC -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>
</dependency>

<!-- H2 Database -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-h2console</artifactId>
</dependency>

<!-- Eureka Discovery Client -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

## API Usage Examples

### Complete Workflow

```bash
# 1. Create first user
curl -X POST http://localhost:8580/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Alice Smith"}'

# Response: {"id": 1, "name": "Alice Smith"}

# 2. Create second user
curl -X POST http://localhost:8580/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Bob Johnson"}'

# Response: {"id": 2, "name": "Bob Johnson"}

# 3. Retrieve first user
curl http://localhost:8580/users/1

# Response: {"id": 1, "name": "Alice Smith"}

# 4. Retrieve second user
curl http://localhost:8580/users/2

# Response: {"id": 2, "name": "Bob Johnson"}

# 5. Retrieve non-existent user
curl http://localhost:8580/users/999

# Response: null
```

## Monitoring and Health Checks

### Service Status

```bash
# Check service health
curl http://localhost:8581/actuator/health

# Response
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP"
    }
  }
}
```

### Service Discovery Status

Verify registration in Eureka:

```
http://localhost:8761
```

Look for **user-service** in the Instance list with status **UP**

## Data Persistence

### Current Setup (In-Memory)

Data is lost when service restarts. This is suitable for development but not production.

### Switching to File-Based H2

Modify `application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/testdb
    driverClassName: org.h2.Driver
```

### Switching to PostgreSQL

1. **Add dependency** in `pom.xml`:

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.6.0</version>
</dependency>
```

2. **Update `application.yaml`**:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/users_db
    username: postgres
    password: your-password
    driver-class-name: org.postgresql.Driver
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQL10Dialect
    hibernate:
      ddl-auto: update
```

## Common Issues and Solutions

### Issue: Service not registering with Eureka

**Symptom**: Service starts but not visible in Eureka dashboard

**Solution**:
1. Verify Service Registry is running on port 8761
2. Check `eureka.client.service-url.defaultZone` in configuration
3. Verify `@EnableDiscoveryClient` annotation is present
4. Review service logs for connection errors

### Issue: 404 Not Found for POST request

**Symptom**: POST /users returns 404

**Solution**:
1. Verify request URL is correct
2. Check `Content-Type: application/json` header
3. Verify JSON body is valid
4. Ensure UserController exists in project

### Issue: H2 Console not accessible

**Symptom**: 404 at http://localhost:8581/h2-console

**Solution**:
1. Verify `spring-boot-h2console` dependency is included
2. Check that service is running
3. Restart the service

## Enhancement Ideas

1. **Add Update Endpoint**: `PUT /users/{id}`
2. **Add Delete Endpoint**: `DELETE /users/{id}`
3. **Add List Users Endpoint**: `GET /users`
4. **Add Validation**: Email, phone number validation
5. **Add Pagination**: For large user lists
6. **Add Search**: Search users by name
7. **Add Authentication**: Secure endpoints with JWT
8. **Add Logging**: Log all operations

## Related Services

- **Service Registry**: Service discovery and registration
- **API Gateway**: Routes requests to this service

## Testing

### Running Tests

```bash
mvn test
```

### Example Test Setup

```java
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTests {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testCreateUser() throws Exception {
        mockMvc.perform(post("/users")
            .contentType("application/json")
            .content("{\"name\": \"Test User\"}"))
            .andExpect(status().isOk());
    }
}
```

## Resources

- [Spring Data JPA Guide](https://spring.io/guides/gs/accessing-data-jpa/)
- [Spring Boot Web Guide](https://spring.io/guides/gs/serving-web-content/)
- [H2 Database Documentation](http://www.h2database.com/)
- [Eureka Client Documentation](https://cloud.spring.io/spring-cloud-netflix/)
