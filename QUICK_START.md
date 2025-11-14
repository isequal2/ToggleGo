# Quick Start Guide - Monolith Mode

## 🚀 Get Started in 5 Minutes

### Step 1: Start Infrastructure

```bash
docker-compose -f docker-compose.monolith.yml up -d
```

This starts:
- PostgreSQL (database)
- RabbitMQ (message broker)
- MinIO (file storage)

### Step 2: Build the Monolith

```bash
cd backend
mvn clean install
```

This builds all modules including the monolith.

### Step 3: Run the Monolith

```bash
cd monolith-service
mvn spring-boot:run
```

Or if you prefer the JAR:

```bash
java -jar backend/monolith-service/target/monolith-service-1.0.0-SNAPSHOT.jar
```

### Step 4: Start Frontend (Optional)

```bash
cd frontend
npm install
npm run dev
```

### Step 5: Test It

1. **Health Check:**
   ```bash
   curl http://localhost:8080/actuator/health
   ```

2. **Swagger UI:**
   Open http://localhost:8080/swagger-ui.html

3. **Upload a File:**
   ```bash
   curl -X POST http://localhost:8080/api/v1/ingest/files \
     -F "file=@fixtures/pain.001.sample.xml"
   ```

## 🎯 What You Get

- **Single Application**: All 10 services in one JVM
- **Port 8080**: All APIs on one port
- **One Database**: Shared PostgreSQL
- **Event-Driven**: Still uses RabbitMQ for decoupling
- **Full Functionality**: All features available

## 📊 Monitoring

- **Health**: http://localhost:8080/actuator/health
- **Metrics**: http://localhost:8080/actuator/prometheus
- **Swagger**: http://localhost:8080/swagger-ui.html
- **RabbitMQ UI**: http://localhost:15672 (guest/guest)

## 🔧 Troubleshooting

### Port Already in Use
Change port in `backend/monolith-service/src/main/resources/application.yml`:
```yaml
server:
  port: 8081
```

### Database Connection Failed
Ensure PostgreSQL is running:
```bash
docker ps | grep postgres
```

### Out of Memory
Increase heap size:
```bash
java -Xmx2g -jar monolith-service.jar
```

## 📚 Next Steps

- Read [MONOLITH_GUIDE.md](MONOLITH_GUIDE.md) for detailed information
- Check [README.md](README.md) for full documentation
- Review API docs at http://localhost:8080/swagger-ui.html

