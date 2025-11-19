# ToggleGo Payments - Codebase Analysis

## Executive Summary

This is a **multi-tenant payment processing middleware** built as a **monolith** (combining 10 microservices) with a React frontend. The system processes Workday payment files (PAIN.001 XML) and transforms them for bank-specific formats.

**Current Status**: Core functionality is implemented and working. Transformation logic is simplified (returns placeholder XML). Ready for enhancements.

---

## Architecture Overview

### Backend Structure

**Monolith Service** (`monolith-service/`)
- Single Spring Boot application combining all 10 services
- Runs on port 8080
- All services share the same database and message broker
- Component scanning configured for all service packages

**Service Modules** (organized as Maven modules):
1. **common** - Shared utilities, models, configs, event publishing
2. **ingest-service** - File upload, storage (MinIO), idempotency
3. **validation-service** - XSD validation (stub), business rules
4. **transform-service** - Bank mapping engine, transformation (simplified)
5. **dispatch-service** - Bank dispatch (dry-run mode)
6. **admin-service** - Mapping management APIs
7. **ack-service** - Acknowledgment processing (stub)
8. **reconcile-service** - Reconciliation logic (stub)
9. **audit-service** - Audit logging (stub)
10. **observability-service** - Metrics/tracing (stub)

### Frontend Structure

**React + TypeScript + Vite**
- Admin UI: Dashboard, Mappings, Simulation, Upload
- Operator UI: Payment Batches, Batch Details
- React Query for data fetching
- TailwindCSS for styling
- Runs on port 3000

---

## Key Components Deep Dive

### 1. Common Module (`backend/common/`)

**Tenant Management**:
- `TenantAware` - Base entity class with `tenantId`, `createdAt`, `updatedAt`
- `TenantContext` - ThreadLocal for tenant ID, falls back to JWT claims
- `TenantFilter` - Servlet filter extracts `X-Tenant-ID` header, uses default if missing

**Event System**:
- `EventPublisher` - Publishes CloudEvents to RabbitMQ
- `EventType` - Enum of event types (INGEST_EVENT, VALIDATION_SUCCESS, etc.)
- Uses CloudEvents v1 format with JSON serialization

**Security**:
- `SecurityConfig` - OAuth2 resource server, CORS, CSRF disabled for dev
- `/api/v1/**` and `/actuator/**` are `permitAll()` for development
- JWT validation configured (but allows anonymous for dev endpoints)

**RabbitMQ**:
- `RabbitMQConfig` - Exchange, message converter, template
- `RabbitMQQueueConfig` - Queues (validation, dispatch, reconcile, audit) with bindings
- Uses `@Qualifier` to avoid bean ambiguity in monolith

**Exception Handling**:
- `GlobalExceptionHandler` - Centralized error handling with structured responses

### 2. Ingest Service (`backend/ingest-service/`)

**Model**: `IngestedFile`
- UUID primary key
- File hash (SHA-256) for idempotency
- Storage path, status, metadata
- Indexed on `(tenant_id, file_hash)` for duplicate detection

**Service**: `IngestService`
- Reads file into `byte[]` to allow multiple reads (hash + storage)
- Calculates SHA-256 hash
- Checks for duplicates by `tenantId + fileHash`
- Stores file in MinIO with path: `{tenantId}/{uuid}/{fileName}`
- Emits `INGEST_EVENT` with file metadata
- `listFiles()` - Returns all files for tenant, ordered by creation date

**Storage**: `StorageService`
- MinIO client initialization
- Auto-creates bucket if missing
- `storeFile()` - Uploads to MinIO
- `retrieveFile()` - Downloads from MinIO

**Controller**: `IngestController`
- `POST /api/v1/ingest/files` - Upload file (multipart/form-data)
  - Returns 201 CREATED on success
  - Returns 409 CONFLICT on duplicate (includes existing file ID)
  - Returns 500 on error
- `GET /api/v1/ingest/files` - List all files for tenant

### 3. Transform Service (`backend/transform-service/`)

**Model**: `BankMapping`
- UUID primary key
- `bankId`, `version`, `mappingDefinition` (JSON string), `isActive`
- Tenant-aware

**Service**: `TransformService`
- `transform()` - Main transformation method
  - Loads mapping by `bankId` and optional `version`
  - Parses mapping definition JSON
  - **CURRENTLY**: Returns placeholder XML `<!-- Transformed content -->`
  - **TODO**: Parse canonical XML, apply field mappings, generate bank-specific XML
- Emits `TRANSFORM_SUCCESS` event

**Repository**: `BankMappingRepository`
- Finds by tenant + bank + version
- Finds latest active version

**Controller**: `TransformController`
- `POST /api/v1/transform/simulate` - Simulation endpoint
  - Parameters: `fileId`, `storagePath`, `bankId`, `mappingVersion` (optional)
  - Returns preview of transformed XML or error

### 4. Admin Service (`backend/admin-service/`)

**Service**: `MappingService`
- `createMapping()` - Creates new mapping version (auto-increments)
- `getMappings()` - Lists all versions for a bank
- `getMapping()` - Gets specific version

**Controller**: `MappingController`
- `POST /api/v1/mappings` - Create mapping
- `GET /api/v1/mappings/{bankId}` - List mappings
- `GET /api/v1/mappings/{bankId}/versions/{version}` - Get specific version

### 5. Validation Service (`backend/validation-service/`)

**Service**: `ValidationService`
- `validateFile()` - Validates file from storage
- **CURRENTLY**: Only checks if XML, no actual XSD validation
- **TODO**: Load PAIN.001 XSD schema, validate against it
- Emits `VALIDATION_SUCCESS` or `VALIDATION_FAILURE` events

**Listener**: `IngestEventListener`
- Listens to `INGEST_EVENT` from RabbitMQ
- Validates file
- Emits validation result event

### 6. Dispatch Service (`backend/dispatch-service/`)

**Service**: `DispatchService`
- `dispatch()` - Dispatches transformed file to bank
- **CURRENTLY**: Dry-run mode (simulated)
- **TODO**: Implement SFTP/HTTPS with mTLS
- Retry logic with exponential backoff
- Emits `DISPATCH_COMPLETE` or `DISPATCH_FAILURE` events

**Listener**: `TransformEventListener`
- Listens to `TRANSFORM_SUCCESS` events
- Dispatches to bank

### 7. Frontend Services (`frontend/src/services/`)

**ingestService.ts**:
- `uploadFile()` - POST multipart form data
- `listFiles()` - GET list of uploaded files
- Sets `X-Tenant-ID: default-tenant` header

**mappingService.ts**:
- `createMapping()` - POST mapping definition
- `getMappings()` - GET mappings for bank
- `getMappingVersion()` - GET specific version

**transformService.ts**:
- `simulate()` - POST simulation request with query params

### 8. Frontend Pages (`frontend/src/pages/admin/`)

**FileUpload.tsx**:
- File input with drag-and-drop UI
- Shows upload status (success/duplicate/error)
- Handles 409 conflicts gracefully

**MappingEditor.tsx**:
- Form to create mappings (bankId + JSON definition)
- Lists existing mappings with versions
- Shows active/inactive status

**SimulationViewer.tsx**:
- Dropdown to select uploaded file (auto-fills fileId/storagePath)
- Input for bankId
- Shows transformation preview or error
- Success/error messages with hints

**Dashboard.tsx**:
- Placeholder dashboard (shows "-" for metrics)
- **TODO**: Implement actual metrics

---

## Data Flow

### File Upload Flow
1. User uploads file via frontend → `POST /api/v1/ingest/files`
2. `IngestService` calculates hash, checks duplicate
3. Stores in MinIO, saves to database
4. Emits `INGEST_EVENT` to RabbitMQ
5. `ValidationService` listener validates file
6. Emits `VALIDATION_SUCCESS` event
7. (Future) `TransformService` listener transforms file
8. (Future) `DispatchService` listener dispatches to bank

### Simulation Flow
1. User selects file from dropdown
2. Enters bankId
3. Frontend calls `POST /api/v1/transform/simulate`
4. `TransformService` loads mapping, applies transformation
5. Returns preview XML (currently placeholder)

---

## Current Limitations & TODOs

### High Priority
1. **Transformation Engine** (`TransformService.applyMapping()`)
   - Currently returns placeholder XML
   - Need to:
     - Parse canonical PAIN.001 XML from storage
     - Apply field mappings from JSON definition
     - Generate bank-specific XML format
     - Handle array transformations
     - Apply format transformations (dates, decimals)

2. **XSD Validation** (`ValidationService`)
   - Currently only checks if XML
   - Need to:
     - Add PAIN.001 XSD schema files
     - Load and validate against schema
     - Report specific validation errors

3. **Dashboard Metrics** (`Dashboard.tsx`)
   - Currently shows placeholders
   - Need to:
     - Add API endpoints for metrics
     - Fetch and display real data

### Medium Priority
4. **Ack Service** - Process acknowledgment files
5. **Reconcile Service** - Match payments with acknowledgments
6. **Audit Service** - Immutable audit logging
7. **Observability** - OpenTelemetry, Prometheus metrics

### Low Priority
8. **SFTP/HTTPS Dispatch** - Actual bank endpoint integration
9. **Full OAuth2** - Complete Keycloak integration
10. **Operator UI** - Complete batch management features

---

## Configuration

### Backend (`application.yml`)
- Server port: 8080
- Database: PostgreSQL on port 5433
- RabbitMQ: localhost:5672
- MinIO: localhost:9000
- Default tenant: `default-tenant`
- Dispatch: dry-run mode (false = actually dispatch)

### Frontend (`vite.config.ts`)
- Port: 3000
- Proxy: `/api` → `http://localhost:8080`

### Docker Compose (`docker-compose.monolith.yml`)
- PostgreSQL: 5433:5432
- RabbitMQ: 5672, 15672 (management)
- MinIO: 9000, 9001 (console)

---

## Database Schema

**Tables** (auto-created by Hibernate):
- `ingested_files` - Uploaded files
- `bank_mappings` - Bank mapping definitions
- `acknowledgment_files` - (stub)
- `reconciliation_records` - (stub)
- `audit_logs` - (stub)

All tables have:
- `tenant_id` (NOT NULL)
- `created_at` (NOT NULL)
- `updated_at`

---

## Event Types

| Event Type | Source | Payload |
|------------|--------|---------|
| `INGEST_EVENT` | ingest-service | fileId, fileName, storagePath, contentType, fileSize |
| `VALIDATION_SUCCESS` | validation-service | fileId, storagePath |
| `VALIDATION_FAILURE` | validation-service | fileId, storagePath, errors |
| `TRANSFORM_SUCCESS` | transform-service | fileId, originalPath, transformedPath, bankId, mappingVersion |
| `TRANSFORM_FAILURE` | transform-service | fileId, error |
| `DISPATCH_COMPLETE` | dispatch-service | fileId, receiptId, bankId |
| `DISPATCH_FAILURE` | dispatch-service | fileId, error |
| `ACK_RECEIVED` | ack-service | (stub) |
| `RECONCILIATION_EVENT` | reconcile-service | (stub) |

---

## Testing Status

- **Unit Tests**: Some tests exist (IngestServiceTest, TransformServiceTest)
- **Integration Tests**: Not implemented
- **E2E Tests**: Script exists (`scripts/run-e2e.sh`) but needs updates

---

## Security Considerations

**Current State**:
- OAuth2 structure in place but allows anonymous for `/api/v1/**`
- Tenant ID from header (defaults to `default-tenant`)
- CORS configured for localhost:3000

**Production Needs**:
- Full OAuth2/OIDC integration
- JWT validation required
- Tenant ID from JWT claims (not header)
- mTLS for bank communications
- Secrets management (Vault/AWS Secrets Manager)

---

## Performance Considerations

- File storage: MinIO (S3-compatible)
- Database: PostgreSQL with indexes on `(tenant_id, file_hash)`
- Event-driven: Async processing via RabbitMQ
- Retry logic: Exponential backoff in dispatch service

---

## Deployment

**Monolith**:
- Single JAR: `monolith-service-1.0.0-SNAPSHOT.jar`
- Run: `java -jar target/monolith-service-1.0.0-SNAPSHOT.jar`
- Docker: Dockerfile exists

**Frontend**:
- Build: `npm run build`
- Serve: Vite dev server or nginx (Dockerfile exists)

**Infrastructure**:
- Docker Compose for local
- Helm charts for Kubernetes (in `helm/`)

---

## Next Steps for Enhancement

1. **Implement Full Transformation Engine**
   - Parse PAIN.001 XML using JAXB or DOM
   - Apply field mappings recursively
   - Generate bank-specific XML
   - Handle transformations (prefix, format, etc.)

2. **Add XSD Validation**
   - Download PAIN.001 XSD schemas
   - Load and validate files
   - Report detailed errors

3. **Complete Dashboard**
   - Add metrics API endpoints
   - Fetch and display real data
   - Add charts/graphs

4. **Enhance Error Handling**
   - Better error messages
   - Retry logic for transient failures
   - Dead letter queues

5. **Add Tests**
   - Unit tests for all services
   - Integration tests for full flow
   - E2E tests with Playwright

---

## File Structure Summary

```
ToggleGo/
├── backend/
│   ├── common/              # Shared utilities, models, configs
│   ├── monolith-service/   # Main application (combines all services)
│   ├── ingest-service/     # File upload & storage
│   ├── validation-service/ # XSD & business rule validation
│   ├── transform-service/  # Bank mapping & transformation
│   ├── dispatch-service/   # Bank dispatch
│   ├── admin-service/       # Mapping management APIs
│   ├── ack-service/         # Acknowledgment processing (stub)
│   ├── reconcile-service/   # Reconciliation (stub)
│   ├── audit-service/       # Audit logging (stub)
│   └── observability-service/ # Metrics/tracing (stub)
├── frontend/
│   ├── src/
│   │   ├── pages/admin/     # Admin UI pages
│   │   ├── pages/operator/  # Operator UI pages
│   │   ├── services/        # API service clients
│   │   └── components/      # React components
│   └── package.json
├── fixtures/                # Sample files (PAIN.001, mappings)
├── docker-compose.monolith.yml
└── README.md
```

---

## Key Design Decisions

1. **Monolith over Microservices**: Chosen for startup cost savings while maintaining modular code
2. **Event-Driven**: RabbitMQ for async processing
3. **Multi-Tenant**: Tenant ID in all queries, ThreadLocal context
4. **Idempotency**: File hash prevents duplicate uploads
5. **Versioned Mappings**: Bank mappings are versioned for rollback capability
6. **Dry-Run Mode**: Dispatch service can run in dry-run for testing

---

## Dependencies

**Backend**:
- Spring Boot 3.2.0
- PostgreSQL driver
- MinIO Java client
- RabbitMQ (Spring AMQP)
- CloudEvents
- Jackson (JSON)
- OpenAPI/Swagger

**Frontend**:
- React 18
- TypeScript 5
- Vite 5
- React Query 5
- TailwindCSS 3
- Axios

---

This analysis provides a complete picture of the codebase. Ready for enhancements!

