# ToggleGo Payments Monolith

This is a monolithic deployment of all microservices combined into a single Spring Boot application.

## Why Monolith?

For startups and smaller deployments, running all services in a single JVM provides:
- **Lower infrastructure costs**: Single server/container instead of 10+
- **Simpler deployment**: One artifact to deploy
- **Easier local development**: Single process to run
- **Faster startup**: No network latency between services
- **Easier debugging**: All logs in one place

## Architecture

All service modules are included as dependencies and run in the same JVM:
- All REST controllers are available on port 8080
- Event-driven communication still uses RabbitMQ (can be in-memory for local dev)
- All databases share the same PostgreSQL instance
- All services share the same MinIO/S3 bucket

## Running the Monolith

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker and Docker Compose (for infrastructure)

### Local Development

1. **Start infrastructure:**
   ```bash
   docker-compose up -d
   ```

2. **Build and run:**
   ```bash
   cd backend
   mvn clean install
   cd monolith-service
   mvn spring-boot:run
   ```

   Or run the JAR:
   ```bash
   java -jar monolith-service/target/monolith-service-1.0.0-SNAPSHOT.jar
   ```

### API Endpoints

All services are available on port 8080:

- **Ingest**: `POST http://localhost:8080/api/v1/ingest/files`
- **Admin/Mappings**: `GET http://localhost:8080/api/v1/mappings/{bankId}`
- **Transform/Simulate**: `POST http://localhost:8080/api/v1/transform/simulate`
- **Ack**: `POST http://localhost:8080/api/v1/ack/files`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **Health**: `http://localhost:8080/actuator/health`
- **Metrics**: `http://localhost:8080/actuator/prometheus`

## Migration Path

When you're ready to scale, you can:
1. Extract individual services into separate modules
2. Deploy them as separate microservices
3. Keep the monolith for development/testing
4. Gradually migrate services as needed

The modular code structure makes this transition easier.

## Configuration

All configuration is in `src/main/resources/application.yml`. You can override with:
- Environment variables
- `application-local.yml` for local overrides
- External config files

## Differences from Microservices

1. **Single Port**: All services on port 8080 (use path-based routing)
2. **In-Process Events**: Events still go through RabbitMQ but can be optimized
3. **Shared Database**: All tables in one database (use schema separation if needed)
4. **Single Log Stream**: All logs together (use structured logging with service tags)

## Performance Considerations

- **Memory**: Ensure JVM has enough heap (recommend 2-4GB)
- **Threading**: Spring Boot handles concurrent requests automatically
- **Database Connections**: Configure connection pool appropriately
- **Event Processing**: RabbitMQ listeners run in separate threads

## Production Deployment

1. Build the JAR:
   ```bash
   mvn clean package
   ```

2. Run with production config:
   ```bash
   java -Xmx2g -jar monolith-service-1.0.0-SNAPSHOT.jar \
     --spring.config.location=classpath:/application.yml,file:/etc/togglegopayments/application-prod.yml
   ```

3. Or use Docker:
   ```bash
   docker build -t togglegopayments-monolith:latest -f monolith-service/Dockerfile .
   docker run -p 8080:8080 togglegopayments-monolith:latest
   ```

