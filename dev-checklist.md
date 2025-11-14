# ToggleGo Payments Middleware - Developer Checklist

## Build & Run
- [x] Monorepo structure created with `/frontend` and `/backend`
- [x] Backend multi-module Maven project setup
- [x] Frontend React + TypeScript + Vite project setup
- [x] Docker Compose configuration for local development
- [ ] All services build successfully (`mvn clean install`)
- [ ] Frontend builds successfully (`npm install && npm run build`)
- [ ] All services start locally via Docker Compose

## Core Services Implementation
- [x] **ingress-service**: Basic structure created
- [x] **ingest-service**: File upload, storage, event emission
- [x] **validation-service**: XSD validation, event listener
- [x] **transform-service**: Mapping engine, simulation API
- [x] **dispatch-service**: Bank dispatch with retry logic
- [x] **ack-service**: Basic structure created
- [x] **reconcile-service**: Basic structure created
- [x] **admin-service**: Mapping management APIs
- [x] **audit-service**: Basic structure created
- [x] **observability-service**: Basic structure created

## Event-Driven Architecture
- [x] CloudEvents format implementation
- [x] RabbitMQ configuration
- [x] Event publisher utility
- [x] Event listeners for validation and dispatch
- [ ] Dead-letter queue configuration
- [ ] Event schema documentation

## Frontend Implementation
- [x] Admin UI layout and navigation
- [x] Mapping editor component
- [x] Simulation viewer component
- [x] File upload component
- [x] Dashboard component
- [x] Operator UI layout
- [x] Payment batches view
- [x] Batch detail view
- [ ] Exception queue view
- [ ] Metrics dashboard integration

## Security & Multi-Tenancy
- [x] Tenant-aware base entity
- [x] Tenant context utility
- [ ] OAuth2/OIDC integration (Keycloak)
- [ ] RBAC implementation (Admin/Operator roles)
- [ ] mTLS configuration for bank endpoints
- [ ] Secrets management integration

## Testing
- [ ] Unit tests for core business logic
- [ ] Integration tests for service pipeline
- [ ] E2E test script (`scripts/run-e2e.sh`)
- [ ] Playwright E2E tests for UI
- [ ] API test collection (Postman/curl)

## API Documentation
- [ ] OpenAPI spec for ingest-service
- [ ] OpenAPI spec for transform-service
- [ ] OpenAPI spec for admin-service
- [ ] OpenAPI spec for all other services
- [ ] Swagger UI accessible for all services

## Infrastructure & Deployment
- [ ] Dockerfiles for each microservice
- [ ] Dockerfile for frontend
- [ ] Helm charts for Kubernetes deployment
- [ ] Kubernetes manifests (deployment, service, configmap)
- [ ] GitHub Actions CI/CD workflows
- [ ] Terraform scripts (optional)

## Documentation
- [x] README with setup instructions
- [x] Sample payment files (PAIN.001, PAIN.002, CAMT.053)
- [ ] Mapping editor guide
- [ ] API documentation
- [ ] Architecture diagram
- [ ] Deployment guide

## Non-Functional Requirements
- [x] Idempotency (file hash check)
- [x] Multi-tenancy (tenant ID in all queries)
- [ ] Audit trail (immutable logging)
- [ ] Distributed tracing (OpenTelemetry)
- [ ] Prometheus metrics
- [ ] Grafana dashboards
- [ ] Error handling and retry logic
- [ ] Dead-letter queue handling

## Additional Features
- [ ] Dry-run mode for dispatch
- [ ] Mapping preview API
- [ ] Exception queue UI
- [ ] Retry controls for failed payments
- [ ] Reconciliation line-level matching
- [ ] Bank profile management UI

## Notes
- Some services are stubbed and need full implementation
- Authentication/authorization needs to be fully integrated
- Storage service needs to be moved to common module or shared
- Full XSD validation needs actual schema files
- Transformation engine needs complete mapping logic
- SFTP/HTTPS dispatch needs actual implementation

