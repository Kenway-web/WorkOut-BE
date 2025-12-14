# Architecture Documentation

## Overview

This backend follows a **Modular Monolith** architecture pattern, designed for long-term maintainability and scalability. The system is organized into isolated domains that can evolve independently while sharing common infrastructure.

## Architectural Principles

### 1. Modular Monolith
- **Domain Isolation**: Each domain is self-contained with its own entities, repositories, services, and controllers
- **Shared Infrastructure**: Common concerns (security, exceptions, events) are centralized
- **Future Microservices Ready**: Domains can be extracted into separate services when needed

### 2. Clean Architecture
- **Layered Structure**: 
  - **API Layer**: Controllers handle HTTP requests/responses
  - **Service Layer**: Business logic and orchestration
  - **Repository Layer**: Data access abstraction
  - **Entity Layer**: Domain models

### 3. Domain-Driven Design (DDD-lite)
- **Bounded Contexts**: Each domain represents a distinct business capability
- **Ubiquitous Language**: Domain entities use business terminology
- **Aggregate Roots**: Entities are organized around aggregate roots

### 4. SOLID Principles
- **Single Responsibility**: Each class has one reason to change
- **Open/Closed**: Open for extension, closed for modification
- **Liskov Substitution**: Interfaces can be substituted
- **Interface Segregation**: Small, focused interfaces
- **Dependency Inversion**: Depend on abstractions

## Domain Structure

Each domain follows this structure:

```
domain/{domain-name}/
├── entity/          # JPA entities (domain models)
├── repository/      # Spring Data JPA repositories
├── service/         # Business logic services
├── dto/             # Request/Response DTOs
├── mapper/          # Entity ↔ DTO mapping (if using MapStruct)
├── event/           # Domain events
└── exception/       # Domain-specific exceptions
```

## Shared Infrastructure

### Common Package (`common/`)

#### Entity
- `BaseEntity`: Common fields (id, createdAt, updatedAt, version)
- `AuditEntity`: Soft delete and audit fields

#### Security
- `JwtTokenProvider`: JWT generation and validation
- `JwtAuthenticationFilter`: Request authentication filter
- `SecurityConfig`: Spring Security configuration
- `RoleBasedAccessControl`: RBAC utilities

#### API Versioning
- `ApiVersion`: Annotation for versioning controllers
- `VersionedRequestMappingHandlerMapping`: Custom handler mapping

#### Exception Handling
- `GlobalExceptionHandler`: Centralized exception handling
- `ErrorResponse`: Standardized error format
- Domain-specific exceptions

#### Events
- `DomainEvent`: Base event interface
- `EventPublisher`: Event publishing abstraction
- `OutboxEvent`: Outbox pattern entity (Kafka-ready)

#### Observability
- `LoggingAspect`: AOP-based logging
- `MetricsCollector`: Metrics collection hooks
- `TraceContext`: Distributed tracing support

#### Utilities
- `IdempotencyKeyValidator`: Idempotency key management
- `RateLimiter`: Rate limiting implementation
- `PageResponse`: Standardized pagination response

## API Design

### Versioning Strategy
- **URL Path Versioning**: `/api/v1/*`, `/api/v2/*`
- **Backward Compatibility**: Old versions remain available
- **Annotation-Based**: `@ApiVersion("v1")` on controllers

### RESTful Principles
- Resource-based URLs
- HTTP verbs (GET, POST, PUT, PATCH, DELETE)
- Standard status codes
- Idempotent operations (via `@Idempotent` annotation)

### OpenAPI/Swagger
- Auto-generated API documentation
- Available at `/swagger-ui.html`
- JWT authentication support

## Database Design

### PostgreSQL
- **Primary Database**: Normalized relational data
- **Partitioning Ready**: High-volume tables designed for partitioning
- **Optimistic Locking**: Version field for concurrency control
- **UUID Primary Keys**: Distributed system friendly

### Redis
- **Caching**: User sessions, exercise catalog, program templates
- **Rate Limiting**: Per-user and per-IP rate limiting
- **Session Storage**: Active refresh tokens

### Flyway Migrations
- **Version Control**: All schema changes are versioned
- **Baseline Support**: Can initialize existing databases
- **Rollback Strategy**: Manual rollback via new migrations

## Security

### Authentication
- **JWT Access Tokens**: Short-lived (default 24 hours)
- **Refresh Tokens**: Long-lived (default 7 days)
- **Device Tracking**: Track user devices and sessions

### Authorization
- **Role-Based Access Control (RBAC)**: USER, ADMIN, COACH roles
- **Method-Level Security**: `@PreAuthorize` annotations
- **Resource-Level Security**: Users can only access their own resources

### Security Features
- **Password Hashing**: BCrypt with salt
- **CORS Configuration**: Configurable CORS policies
- **Rate Limiting**: Per-user and per-IP limits
- **Idempotency**: Prevent duplicate requests

## Event-Driven Architecture

### Outbox Pattern
- **Transactional Events**: Events written to outbox table in same transaction
- **Kafka Ready**: Outbox events can be consumed and published to Kafka
- **Eventual Consistency**: Supports eventual consistency patterns

### Domain Events
- **Event Interface**: `DomainEvent` interface for all events
- **Event Publisher**: Abstraction for publishing events
- **Future Integration**: Ready for Kafka, RabbitMQ, etc.

## Scalability Considerations

### Horizontal Scaling
- **Stateless Design**: No server-side session storage
- **Database Connection Pooling**: HikariCP configured
- **Redis Clustering**: Ready for Redis cluster
- **Kubernetes HPA**: Horizontal Pod Autoscaler configured

### Performance
- **Connection Pooling**: Optimized HikariCP settings
- **Batch Operations**: JPA batch inserts/updates
- **Caching Strategy**: Redis for frequently accessed data
- **Database Indexes**: Strategic indexes on foreign keys and query fields

### Partitioning Strategy
- **Time-Based Partitioning**: High-volume tables (sessions, metrics, events)
- **Partition Pruning**: Queries automatically use correct partitions
- **Archival Ready**: Old partitions can be archived

## Observability

### Logging
- **Structured Logging**: JSON format in production
- **AOP Logging**: Automatic method execution logging
- **Log Levels**: Configurable per package

### Metrics
- **Actuator Endpoints**: `/actuator/metrics`, `/actuator/prometheus`
- **Custom Metrics**: Hooks for custom metric collection
- **Health Checks**: Database and Redis health indicators

### Distributed Tracing
- **Trace Context**: MDC-based trace ID propagation
- **Integration Ready**: Ready for Jaeger, Zipkin, etc.

## Deployment

### Docker
- **Multi-Stage Build**: Optimized production image
- **Health Checks**: Built-in health check endpoint
- **Non-Root User**: Runs as non-root user

### Kubernetes
- **Deployment**: Configurable replicas
- **Service**: LoadBalancer type
- **ConfigMap**: Externalized configuration
- **Secrets**: Secure secret management
- **HPA**: Auto-scaling based on CPU/memory

## Future Extensibility

### Microservices Migration
- **Domain Boundaries**: Clear domain boundaries enable extraction
- **API Gateway Ready**: Can be fronted by API gateway
- **Service Mesh Ready**: Can integrate with service mesh

### Multi-Region
- **Database Replication**: Ready for read replicas
- **Cache Invalidation**: Patterns for cache invalidation
- **API Gateway**: Integration points for multi-region routing

### ML/Analytics
- **Event Schema**: Analytics events designed for ML pipelines
- **Feature Store**: Integration points for feature stores
- **Batch Processing**: Hooks for batch processing jobs

## Best Practices

### Code Organization
- **Package by Feature**: Domains organized by business capability
- **Dependency Direction**: Dependencies flow inward (API → Service → Repository)
- **Interface Segregation**: Small, focused interfaces

### Testing Strategy
- **Unit Tests**: Service layer and utilities
- **Integration Tests**: Repository and API layers
- **Test Containers**: PostgreSQL and Redis in tests

### Error Handling
- **Centralized Exception Handling**: Global exception handler
- **Standardized Error Format**: Consistent error responses
- **Domain-Specific Exceptions**: Clear exception hierarchy

### API Evolution
- **Versioning**: URL path versioning for backward compatibility
- **Deprecation Strategy**: Old versions remain available
- **Breaking Changes**: New versions for breaking changes


