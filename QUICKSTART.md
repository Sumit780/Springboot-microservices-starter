# Quick Start Guide

Get your microservices up and running in 5 minutes!

## Prerequisites

- **Java 17+**: `java -version`
- **Maven 3.8+**: `mvn -version`
- **3 Terminal Windows**: For running 3 services

## The 3-Step Setup

### Step 1: Start Service Registry (1 minute)

```bash
cd service-registry
mvn spring-boot:run
```

**Wait for**:
```
Tomcat started on port(s): 8761 (http)
```

**Verify**: Open http://localhost:8761 in browser (shows empty registry)

---

### Step 2: Start User Service (1 minute)

Open a **new terminal** and run:

```bash
cd user-service
mvn spring-boot:run
```

**Wait for**:
```
Tomcat started on port(s): 8581 (http)
```

**Verify**: Refresh http://localhost:8761 - you'll see **user-service** registered

---

### Step 3: Start API Gateway (1 minute)

Open a **third terminal** and run:

```bash
cd api-gateway
mvn spring-boot:run
```

**Wait for**:
```
Tomcat started on port(s): 8580 (http)
```

**Verify**: Refresh http://localhost:8761 - you'll see **api-gateway** registered

---

## Test the System (2 minutes)

### Create a User

Open a terminal (or use online tools like Postman):

```bash
curl -X POST http://localhost:8580/users \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe"}'
```

**Expected Response**:
```json
{"id": 1, "name": "John Doe"}
```

### Get the User

```bash
curl http://localhost:8580/users/1
```

**Expected Response**:
```json
{"id": 1, "name": "John Doe"}
```

---

## Key URLs

| Service | Dashboard | Port |
|---------|-----------|------|
| **Eureka** (Registry) | http://localhost:8761 | 8761 |
| **User Service Direct** | http://localhost:8581 | 8581 |
| **API Gateway** | http://localhost:8580 | 8580 |
| **H2 Database Console** | http://localhost:8581/h2-console | 8581 |

---

## Architecture at a Glance

```
Your App
    ↓
API Gateway (8580) - Single entry point
    ↓
Service Registry (8761) - Knows where services are
    ↓
User Service (8581) - Manages user data
    ↓
H2 Database - Stores users
```

---

## Common Next Steps

### View All Services

Go to: http://localhost:8761

### Inspect Database

Go to: http://localhost:8581/h2-console
- **JDBC URL**: jdbc:h2:mem:testdb
- **User**: sa
- **Password**: (leave empty)

### Add More Users

```bash
curl -X POST http://localhost:8580/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Jane Smith"}'
```

### Stop Services

Press `Ctrl+C` in each terminal

---

## Troubleshooting

### Port Already in Use

```bash
# Find what's using port (e.g., 8761)
lsof -i :8761

# Kill it
kill -9 <PID>
```

### Services Not Showing in Eureka

1. Check all 3 terminals are running
2. Wait 30 seconds for heartbeats
3. Refresh the Eureka dashboard

### Connection Refused

Make sure Service Registry is running FIRST before other services

---

## Full Documentation

- [Main README](../README.md) - Full architecture and features
- [Service Registry Docs](../service-registry/README.md) - Eureka details
- [User Service Docs](../user-service/README.md) - API endpoints and database
- [API Gateway Docs](../api-gateway/README.md) - Routing and load balancing

---

**That's it!** Your microservices are now running. Time to explore! 🚀
