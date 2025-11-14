# Monolith Deployment Guide

## Overview

The monolith combines all 10 microservices into a single Spring Boot application. This is ideal for:
- **Startups** with limited infrastructure budget
- **Small to medium** deployments
- **Faster development** cycles
- **Simpler operations** and debugging

## Architecture

```
┌─────────────────────────────────────────┐
│      Monolith Application (Port 8080)   │
├─────────────────────────────────────────┤
│  ┌──────────┐  ┌──────────┐  ┌──────┐ │
│  │ Ingest   │  │ Validate │  │ ...  │ │
│  └──────────┘  └──────────┘  └──────┘ │
│  ┌──────────┐  ┌──────────┐  ┌──────┐ │
│  │Transform │  │ Dispatch │  │ ...  │ │
│  └──────────┘  └──────────┘  └──────┘ │
│  ┌──────────┐  ┌──────────┐  ┌──────┐ │
│  │   Ack    │  │ Reconcile│  │ ...  │ │
│  └──────────┘  └──────────┘  └──────┘ │
└─────────────────────────────────────────┘
         │              │              │
         ▼              ▼              ▼
    PostgreSQL      RabbitMQ        MinIO/S3
```

## Benefits

### Cost Savings
- **1 server** instead of 10+ containers
- **1 database** connection pool
- **Lower memory** footprint (shared JVM)
- **Simpler monitoring** (one application)

### Operational Simplicity
- **Single deployment** artifact
- **One log stream** to monitor
- **Easier debugging** (all code in one process)
- **Faster local development** (one command to start)

### Performance
- **No network latency** between services
- **Direct method calls** instead of HTTP
- **Shared memory** for caching
- **Single transaction** context when needed

## Running the Monolith

### Development

```bash
# 1. Start infrastructure
docker-compose -f docker-compose.monolith.yml up -d

# 2. Build
cd backend
mvn clean install

# 3. Run
cd monolith-service
mvn spring-boot:run
```

### Production

```bash
# Build JAR
mvn clean package -DskipTests

# Run with production settings
java -Xmx2g -Xms1g \
  -jar monolith-service/target/monolith-service-1.0.0-SNAPSHOT.jar \
  --spring.profiles.active=prod
```

### Docker

```bash
# Build image
docker build -t togglegopayments-monolith:latest \
  -f backend/monolith-service/Dockerfile backend/

# Run container
docker run -d \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/togglegopayments \
  -e SPRING_RABBITMQ_HOST=host.docker.internal \
  togglegopayments-monolith:latest
```

## API Endpoints

All endpoints are on port 8080:

| Service | Endpoint | Method |
|---------|----------|--------|
| Ingest | `/api/v1/ingest/files` | POST |
| Admin | `/api/v1/mappings` | GET, POST |
| Transform | `/api/v1/transform/simulate` | POST |
| Ack | `/api/v1/ack/files` | POST |
| Swagger | `/swagger-ui.html` | GET |
| Health | `/actuator/health` | GET |
| Metrics | `/actuator/prometheus` | GET |

## Configuration

### Memory Settings

For production, allocate sufficient heap:

```bash
java -Xmx4g -Xms2g -jar monolith-service.jar
```

### Database Connection Pool

In `application.yml`:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
```

### RabbitMQ

Events still use RabbitMQ for:
- **Decoupling**: Services don't directly depend on each other
- **Reliability**: Message persistence and retry
- **Scalability**: Can split to microservices later

For local dev, you can use in-memory queue (Spring AMQP).

## Monitoring

### Health Checks

```bash
curl http://localhost:8080/actuator/health
```

### Metrics

```bash
curl http://localhost:8080/actuator/prometheus
```

### Logs

All services log to the same stream. Use structured logging with service tags:

```yaml
logging:
  pattern:
    json: true
  level:
    com.togglegopayments.ingest: DEBUG
    com.togglegopayments.transform: INFO
```

## Migration Path

When you need to scale:

1. **Keep monolith** for development
2. **Extract services** one at a time
3. **Deploy separately** when needed
4. **Gradual migration** - no big bang

The modular code structure makes extraction straightforward.

## Troubleshooting

### Out of Memory

Increase heap size:
```bash
java -Xmx4g -jar monolith-service.jar
```

### Port Conflicts

Change port in `application.yml`:
```yaml
server:
  port: 8081
```

### Database Connections

Check connection pool settings and database max connections.

### Event Processing

If RabbitMQ is slow, check queue lengths in management UI:
http://localhost:15672

## Best Practices

1. **Use profiles** for different environments
2. **Monitor memory** usage closely
3. **Set up alerts** for health endpoints
4. **Use structured logging** for easier debugging
5. **Keep modules separate** for future extraction

