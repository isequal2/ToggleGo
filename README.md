# ToggleGo Payments Middleware

A secure, multi-tenant middleware system for processing Workday payment files and dispatching them to banks.

## Architecture

This is a monorepo containing:
- **Frontend**: React + TypeScript + Vite application
- **Backend**: Java + Spring Boot (available as monolith or microservices)

**Recommended for Startups:** Use the **monolith** deployment (single JAR) to reduce infrastructure costs. See [MONOLITH_GUIDE.md](MONOLITH_GUIDE.md) for details.

## Quick Start

### Prerequisites

Before starting, ensure you have the following installed:

- **Node.js 18+** and npm/pnpm
  ```bash
  node --version  # Should be 18 or higher
  npm --version
  ```

- **Java 17+** and Maven 3.8+
  ```bash
  java -version  # Should be 17 or higher
  mvn --version  # Should be 3.8 or higher
  ```

- **Docker and Docker Compose**
  ```bash
  docker --version
  docker-compose --version
  ```

### Detailed Setup Instructions

**Quick Start:** See [QUICK_START.md](QUICK_START.md) for the fastest way to get running.

#### Step 1: Start Infrastructure Services (Docker)

Start the required infrastructure services (PostgreSQL, RabbitMQ, MinIO) using Docker Compose:

```bash
# From the project root directory
docker-compose -f docker-compose.monolith.yml up -d
```

**Verify infrastructure is running:**
```bash
# Check Docker containers are healthy
docker ps

# You should see:
# - toggleg-go-postgres (healthy)
# - toggleg-go-rabbitmq (healthy)
# - toggleg-go-minio (healthy)
```

**Wait for services to be ready** (about 10-15 seconds):
```bash
# Check PostgreSQL is ready
docker exec toggleg-go-postgres pg_isready -U togglegouser

# Check RabbitMQ is ready
docker exec toggleg-go-rabbitmq rabbitmq-diagnostics ping
```

#### Step 2: Build the Backend

Build all backend modules including the monolith service:

```bash
# Navigate to backend directory
cd backend

# Build all modules (this may take a few minutes on first run)
mvn clean install

# This will:
# - Compile all service modules
# - Run unit tests
# - Package JAR files
# - Create monolith-service-1.0.0-SNAPSHOT.jar
```

**Note:** If you've already built the project, you can skip this step and go directly to Step 3.

#### Step 3: Start the Backend Server

You can run the backend in two ways:

**Option A: Using Maven (Recommended for Development)**
```bash
# From the backend directory
cd monolith-service
mvn spring-boot:run

# The server will start on port 8080
# You'll see Spring Boot startup logs
```

**Option B: Using the JAR file**
```bash
# From the project root
java -jar backend/monolith-service/target/monolith-service-1.0.0-SNAPSHOT.jar
```

**Verify backend is running:**
```bash
# Check if port 8080 is in use
lsof -ti:8080

# Test health endpoint
curl http://localhost:8080/actuator/health

# Expected response:
# {"status":"UP","components":{"db":{"status":"UP"},...}}
```

**Backend will be available at:**
- API Base URL: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health Check: http://localhost:8080/actuator/health
- Metrics: http://localhost:8080/actuator/prometheus

#### Step 4: Start the Frontend Server

In a **new terminal window** (keep the backend running):

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies (only needed on first run or after package.json changes)
npm install

# Start the development server
npm run dev
```

**Verify frontend is running:**
```bash
# Check if port 3000 (or 5173) is in use
lsof -ti:3000 || lsof -ti:5173

# Open in browser
# http://localhost:3000 (or http://localhost:5173)
```

**Frontend will be available at:**
- Development Server: http://localhost:3000 (or http://localhost:5173)

#### Step 5: Verify Everything is Working

1. **Check all services are running:**
   ```bash
   # Infrastructure (Docker)
   docker ps
   
   # Backend (Java process)
   ps aux | grep monolith | grep -v grep
   
   # Frontend (Node process)
   ps aux | grep "vite\|node" | grep -v grep
   ```

2. **Test the backend API:**
   ```bash
   # Health check
   curl http://localhost:8080/actuator/health
   
   # Upload a sample file
   curl -X POST http://localhost:8080/api/v1/ingest/files \
     -F "file=@fixtures/pain.001.sample.xml"
   ```

3. **Access the UI:**
   - Open http://localhost:3000 in your browser
   - You should see the ToggleGo Payments application

### Running in Background

If you want to run servers in the background:

**Backend:**
```bash
# Using Maven
cd backend/monolith-service
nohup mvn spring-boot:run > backend.log 2>&1 &

# Or using JAR
nohup java -jar backend/monolith-service/target/monolith-service-1.0.0-SNAPSHOT.jar > backend.log 2>&1 &
```

**Frontend:**
```bash
cd frontend
nohup npm run dev > frontend.log 2>&1 &
```

**To stop background processes:**
```bash
# Find and kill backend
lsof -ti:8080 | xargs kill

# Find and kill frontend
lsof -ti:3000 | xargs kill
# or
lsof -ti:5173 | xargs kill
```

### Stopping Services

**Stop infrastructure (Docker):**
```bash
docker-compose -f docker-compose.monolith.yml down
```

**Stop backend:**
- If running in foreground: Press `Ctrl+C`
- If running in background: `kill <process-id>` or `lsof -ti:8080 | xargs kill`

**Stop frontend:**
- If running in foreground: Press `Ctrl+C`
- If running in background: `kill <process-id>` or `lsof -ti:3000 | xargs kill`

### Troubleshooting

#### Port Already in Use

**Backend port 8080 is already in use:**
```bash
# Find what's using port 8080
lsof -ti:8080

# Kill the process (replace <PID> with actual process ID)
kill <PID>

# Or change the port in application.yml
# Edit: backend/monolith-service/src/main/resources/application.yml
# Change: server.port: 8080 to server.port: 8081
```

**Frontend port 3000 or 5173 is already in use:**
```bash
# Find what's using the port
lsof -ti:3000
lsof -ti:5173

# Kill the process or change port in vite.config.ts
```

#### Database Connection Failed

**Error: "Connection refused" or "Connection timeout"**
```bash
# Check if PostgreSQL container is running
docker ps | grep postgres

# Check if it's healthy
docker exec toggleg-go-postgres pg_isready -U togglegouser

# Check logs
docker logs toggleg-go-postgres

# Restart the container
docker restart toggleg-go-postgres

# Verify connection details in application.yml match docker-compose
# Port should be 5433 (host) -> 5432 (container)
```

#### RabbitMQ Connection Failed

**Error: "Connection refused" to RabbitMQ**
```bash
# Check if RabbitMQ container is running
docker ps | grep rabbitmq

# Check if it's healthy
docker exec toggleg-go-rabbitmq rabbitmq-diagnostics ping

# Check logs
docker logs toggleg-go-rabbitmq

# Access RabbitMQ Management UI
# http://localhost:15672
# Username: togglegouser
# Password: togglegopass
```

#### Backend Won't Start

**Error: "Port 8080 already in use"**
- See "Port Already in Use" section above

**Error: "Cannot connect to database"**
- Ensure Docker containers are running: `docker ps`
- Wait 10-15 seconds after starting containers for them to be ready
- Check database credentials in `application.yml`

**Error: "Out of Memory"**
```bash
# Increase heap size when running JAR
java -Xmx2g -jar backend/monolith-service/target/monolith-service-1.0.0-SNAPSHOT.jar

# Or set MAVEN_OPTS for Maven
export MAVEN_OPTS="-Xmx2g"
mvn spring-boot:run
```

**Error: "ClassNotFoundException" or build errors**
```bash
# Clean and rebuild
cd backend
mvn clean install

# If that doesn't work, clean Maven cache
rm -rf ~/.m2/repository/com/togglegopayments
mvn clean install
```

#### Frontend Won't Start

**Error: "Port 3000 already in use"**
```bash
# Find and kill the process
lsof -ti:3000 | xargs kill

# Or use a different port
# Edit vite.config.ts and change server.port
```

**Error: "Module not found" or dependency errors**
```bash
# Delete node_modules and reinstall
cd frontend
rm -rf node_modules package-lock.json
npm install
```

**Error: "Cannot connect to backend"**
- Ensure backend is running on port 8080
- Check backend health: `curl http://localhost:8080/actuator/health`
- Verify frontend API configuration in `src/services/*.ts`

#### Docker Issues

**Containers won't start:**
```bash
# Check Docker is running
docker ps

# Check for port conflicts
lsof -ti:5433  # PostgreSQL
lsof -ti:5672  # RabbitMQ
lsof -ti:9000  # MinIO

# Remove old containers and start fresh
docker-compose -f docker-compose.monolith.yml down
docker-compose -f docker-compose.monolith.yml up -d
```

**Containers are unhealthy:**
```bash
# Check container logs
docker logs toggleg-go-postgres
docker logs toggleg-go-rabbitmq
docker logs toggleg-go-minio

# Restart containers
docker-compose -f docker-compose.monolith.yml restart
```

#### General Issues

**Services start but don't connect:**
1. Wait 10-15 seconds after starting Docker containers
2. Verify all containers are "healthy": `docker ps`
3. Check application logs for connection errors
4. Verify ports in `application.yml` match docker-compose ports

**Build takes too long:**
- First build downloads all dependencies (can take 5-10 minutes)
- Subsequent builds are much faster
- Use `mvn clean install -DskipTests` to skip tests during development

**Need to reset everything:**
```bash
# Stop all services
docker-compose -f docker-compose.monolith.yml down
lsof -ti:8080 | xargs kill
lsof -ti:3000 | xargs kill

# Clean build artifacts
cd backend
mvn clean

# Remove Docker volumes (WARNING: deletes all data)
docker-compose -f docker-compose.monolith.yml down -v

# Start fresh
docker-compose -f docker-compose.monolith.yml up -d
cd backend && mvn clean install
```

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
