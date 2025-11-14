# ToggleGo Payments Middleware

A secure, multi-tenant middleware system for processing Workday payment files and dispatching them to banks.

## Architecture

This is a monorepo containing:
- **Frontend**: React + TypeScript + Vite application
- **Backend**: Java + Spring Boot (available as monolith or microservices)

**Recommended for Startups:** Use the **monolith** deployment (single JAR) to reduce infrastructure costs. See [MONOLITH_GUIDE.md](MONOLITH_GUIDE.md) for details.

## Quick Start

### Prerequisites

- Node.js 18+ and npm/pnpm
- Java 17+ and Maven 3.8+
- Docker and Docker Compose

### Local Development (Monolith - Recommended for Startups)

**Quick Start:** See [QUICK_START.md](QUICK_START.md) for the fastest way to get running.

1. **Start infrastructure services:**
   ```bash
   docker-compose -f docker-compose.monolith.yml up -d
   ```

2. **Build and run monolith (single application):**
   ```bash
   cd backend
   mvn clean install
   cd monolith-service
   mvn spring-boot:run
   ```
   
   Or run the JAR:
   ```bash
   java -jar backend/monolith-service/target/monolith-service-1.0.0-SNAPSHOT.jar
   ```

3. **Start frontend:**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

4. **Access the application:**
   - Backend API: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - Frontend: http://localhost:3000

### Alternative: Microservices Mode

If you want to run services separately (for development/testing):

1. **Start infrastructure:**
   ```bash
   docker-compose up -d
   ```

2. **Start each service individually:**
   ```bash
   cd backend
   mvn clean install
   # Then run each service's main class or JAR
   ```

## Project Structure

```
ToggleGo/
├── frontend/          # React + TypeScript frontend
├── backend/           # Spring Boot (monolith or microservices)
│   ├── common/        # Shared utilities and models
│   ├── monolith-service/  # Single JAR combining all services ⭐
│   ├── ingest-service/
│   ├── validation-service/
│   ├── transform-service/
│   ├── dispatch-service/
│   ├── admin-service/
│   └── ...
├── scripts/           # Utility scripts
├── fixtures/          # Sample payment files
├── helm/              # Kubernetes Helm charts
└── docker-compose.monolith.yml # Simplified infrastructure
```

## Services

### Backend (Monolith or Microservices)

All services are available as:
- **Monolith**: Single JAR with all services on port 8080 (recommended for startups)
- **Microservices**: Separate deployable services on different ports

Services include:
- **ingest-service**: Stores files and emits ingest events
- **validation-service**: Validates files against XSD/business rules
- **transform-service**: Transforms canonical data to bank-specific formats
- **dispatch-service**: Sends files to banks via SFTP/HTTPS
- **ack-service**: Processes acknowledgment files
- **reconcile-service**: Matches payments with acknowledgments
- **admin-service**: Administrative APIs (tenants, users, mappings)
- **audit-service**: Immutable audit logging
- **observability-service**: Metrics and tracing

### Frontend Applications

- **Admin UI**: Mapping editor, simulation, dashboards (`/admin`)
- **Operator UI**: Payment batches, reconciliation, retries (`/operator`)

## Testing

- **Unit Tests**: `mvn test` (backend), `npm test` (frontend)
- **Integration Tests**: `mvn verify` (backend)
- **E2E Tests**: `npm run test:e2e` (frontend), `./scripts/run-e2e.sh` (full flow)

## API Documentation

- **Monolith**: http://localhost:8080/swagger-ui.html
- **Microservices**: http://localhost:8085/swagger-ui.html (admin-service)
- OpenAPI specs: `docs/api/`

## Sample Data

Sample payment files are available in the `fixtures/` directory:
- `pain.001.sample.xml` - Payment initiation file
- `pain.002.sample.xml` - Payment status report
- `camt.053.sample.xml` - Bank statement

## Documentation

- [Developer Checklist](dev-checklist.md)
- [Mapping Editor Guide](docs/mapping-editor-guide.md)
- [API Documentation](docs/api/)

## Deployment

### Monolith (Recommended for Startups)

```bash
# Build
cd backend && mvn clean package

# Run
java -jar monolith-service/target/monolith-service-1.0.0-SNAPSHOT.jar
```

Or with Docker:
```bash
docker build -t togglegopayments-monolith -f backend/monolith-service/Dockerfile backend/
docker run -p 8080:8080 togglegopayments-monolith
```

### Microservices (Kubernetes)

```bash
helm install togglegopayments ./helm/togglegopayments
```

### Docker Compose

```bash
docker-compose -f docker-compose.monolith.yml up -d
```

## Development Status

See [dev-checklist.md](dev-checklist.md) for implementation status and remaining tasks.

## License

Proprietary
