# ToggleGo Payments Middleware

A secure, multi-tenant middleware system for processing Workday payment files and dispatching them to banks. This platform is designed to handle high-volume financial data with strict validation, transformation, and audit requirements.

## 🏛 Architecture Overview

ToggleGo follows a modular, event-driven architecture using **Java (Spring Boot)** for the backend and **React (Vite/TypeScript)** for the frontend.

### Deployment Modes
- **Monolith Mode (Recommended)**: Combines all microservices into a single JAR. Ideal for cost-efficient infrastructure and simpler local development. Port: `8080`.
- **Microservices Mode**: Individual services run independently for massive scale.

---

## 🚀 Quick Start (Monolith Mode)

### 1. Prerequisites
- **Java 17+**
- **Node.js 18+**
- **Docker & Docker Compose**
- **Maven 3.8+**

### 2. Infrastructure Setup
Start the required services (PostgreSQL, RabbitMQ, MinIO):
```bash
docker-compose -f docker-compose.monolith.yml up -d
```

### 3. Build & Run Backend
```bash
cd backend
mvn clean install -DskipTests
cd monolith-service
mvn spring-boot:run
```
*Backend runs at: http://localhost:8080*

### 4. Build & Run Frontend
In a new terminal:
```bash
cd frontend
npm install
npm run dev
```
*Frontend runs at: http://localhost:3000 (or 5173)*

---

## 🔐 Administrative Access

### Default Admin Account
A super-admin account is initialized on startup:
- **Email**: `admin@togglegopayments.com`
- **Password**: `[configured-password]` (See `application.yml`)
- **Login URL**: http://localhost:3000/auth/login

---

## 💾 Infrastructure & Database

### Database Connection (PostgreSQL)
- **Host**: `localhost` | **Port**: `5433`
- **Database**: `togglegopayments` | **User**: `togglegouser`
- **JDBC**: `jdbc:postgresql://localhost:5433/togglegopayments`

**Direct Access via Docker:**
```bash
docker exec -it toggleg-go-postgres psql -U togglegouser -d togglegopayments
```

### Infrastructure Services
- **RabbitMQ (Console)**: http://localhost:15672 (guest/guest)
- **MinIO (Storage Console)**: http://localhost:9001 (minioadmin/minioadmin)
- **Swagger API Docs**: http://localhost:8080/swagger-ui.html

---

## 📦 Project Structure & Services

### Backend Modules (`/backend`)
- **`monolith-service`**: Unified entry point for all functionality.
- **`ingest-service`**: File upload and initial storage.
- **`validation-service`**: XSD and business rule validation.
- **`transform-service`**: Mapping engine (Workday XML to Bank formats).
- **`dispatch-service`**: Bank delivery via SFTP/HTTPS.
- **`admin-service`**: Management of tenants, users, and mappings.
- **`reconcile-service`**: Matching payments with bank acknowledgments.

### Frontend Features (`/frontend`)
- **Admin Dashboard**: Real-time stats and health monitoring.
- **Mapping Editor**: Visual tool for managing bank-specific transformations.
- **File Management**: Upload and track payment lifecycle.
- **User Management**: Role-based access and tenant isolation.

---

## 🛠 Troubleshooting

| Issue | Solution |
| :--- | :--- |
| **Port 8080 busy** | Kill existing process: `lsof -ti:8080 | xargs kill` |
| **Database Failed** | Check if Docker container is up: `docker ps` |
| **Maven Errors** | Ensure Java 17+ and run `mvn clean install` |
| **Frontend blank** | Ensure backend is running and check console for CORS/Auth errors |

---

## 📜 License
Proprietary. Optimized for production-readiness.
