# Workout App Backend

Production-grade, scalable Spring Boot backend for a global Workout & Fitness platform.

## Architecture

This backend follows a **Modular Monolith** architecture with **Clean Architecture** principles and **Domain-Driven Design (DDD-lite)**. The system is designed for:

- **High scalability** (millions of DAUs)
- **Horizontal scalability**
- **Feature isolation**
- **Backward-compatible API evolution**
- **Multi-region deployment readiness**
- **Analytics & ML readiness**

## Tech Stack

- **Backend Framework**: Java 17, Spring Boot 3.2.0
- **Database**: PostgreSQL (primary), Redis (caching, sessions)
- **Security**: JWT + Refresh Tokens, OAuth2 extensibility
- **API**: REST (versioned), OpenAPI/Swagger
- **Deployment**: Docker, Kubernetes-ready
- **Observability**: Structured logging, metrics hooks, distributed tracing ready

## Project Structure

```
src/main/java/com/workoutapp/
├── WorkoutAppApplication.java
├── config/              # Spring configuration
├── common/              # Shared infrastructure
│   ├── entity/         # Base entities
│   ├── exception/      # Exception handling
│   ├── event/          # Domain events
│   ├── security/       # JWT, RBAC
│   ├── api/            # API versioning
│   └── observability/ # Logging, metrics, tracing
├── domain/              # 12 isolated domains
│   ├── identity/       # Auth & Access
│   ├── profile/        # User Profile
│   ├── exercise/       # Exercises Catalog
│   ├── program/        # Workout Programs
│   ├── session/        # Workout Sessions
│   ├── metrics/        # Tracking & Metrics
│   ├── goals/          # Goals & Streaks
│   ├── nutrition/      # Nutrition (Macros)
│   ├── notification/   # Notifications
│   ├── admin/          # Admin & Moderation
│   └── analytics/      # Analytics Events
└── api/v1/             # Versioned API controllers
```

## Domains

Each domain is isolated with its own:
- Entities
- Repositories
- Services
- DTOs
- Controllers

### 1. Identity & Access
- User signup/login
- JWT authentication
- Refresh tokens
- Device/session tracking
- Role-based access (USER, ADMIN, COACH)

### 2. User Profile
- Profile management
- User preferences
- Settings

### 3. Exercises Catalog
- Exercise database
- Search and filtering
- Categories, muscle groups, equipment

### 4. Workout Programs
- Program creation
- Templates
- Phases

### 5. Workout Sessions
- Session tracking
- Exercise logging
- Set records

### 6. Tracking & Metrics
- Metrics recording
- Aggregation
- History

### 7. Goals & Streaks
- Goal setting
- Streak calculation
- Progress tracking

### 8. Nutrition
- Macro tracking
- Targets
- Plans

### 9. Notifications
- Notification creation
- Preferences
- Delivery

### 10. Admin & Moderation
- Admin operations
- Moderation
- Audit logs

### 11. Analytics Events
- Event tracking
- ML-ready schema

### 12. Public APIs
- Public endpoints (exercises, programs)

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.9+
- PostgreSQL 15+
- Redis 7+

### Local Development

1. **Start dependencies**:
   ```bash
   docker-compose up -d postgres redis
   ```

2. **Configure application**:
   - Copy `application.yml` and update database/Redis credentials if needed
   - Set `JWT_SECRET` environment variable (minimum 32 characters)

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access**:
   - API: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - Health: http://localhost:8080/actuator/health

### Docker

Build and run with Docker Compose:

```bash
docker-compose up --build
```

### Kubernetes

1. **Create secrets**:
   ```bash
   kubectl create secret generic workoutapp-secrets \
     --from-literal=database.username=workoutapp \
     --from-literal=database.password=CHANGE_ME \
     --from-literal=jwt.secret=CHANGE_ME_MINIMUM_32_CHARACTERS
   ```

2. **Apply manifests**:
   ```bash
   kubectl apply -f k8s/configmap.yaml
   kubectl apply -f k8s/deployment.yaml
   kubectl apply -f k8s/hpa.yaml
   ```

## API Documentation

API documentation is available via Swagger UI at `/swagger-ui.html` when running the application.

### API Versioning

APIs are versioned using URL path: `/api/v1/*`, `/api/v2/*`, etc.

### Authentication

1. **Signup/Login**:
   ```bash
   POST /api/v1/auth/signup
   POST /api/v1/auth/login
   ```

2. **Use access token**:
   ```bash
   Authorization: Bearer <access_token>
   ```

3. **Refresh token**:
   ```bash
   POST /api/v1/auth/refresh
   ```

## Database Migrations

Flyway manages database migrations. Migrations are located in `src/main/resources/db/migration/`.

## Configuration

### Environment Variables

- `SPRING_PROFILES_ACTIVE`: `dev` or `prod`
- `DATABASE_URL`: PostgreSQL connection string
- `DATABASE_USERNAME`: Database username
- `DATABASE_PASSWORD`: Database password
- `REDIS_HOST`: Redis host
- `REDIS_PORT`: Redis port
- `JWT_SECRET`: JWT signing secret (minimum 32 characters)

### Profiles

- **dev**: H2/PostgreSQL, relaxed security, detailed logging
- **prod**: PostgreSQL, strict security, structured logging

## Testing

```bash
# Run all tests
mvn test

# Run with test containers
mvn test -Dspring.profiles.active=test
```

## Production Considerations

1. **Security**:
   - Change default JWT secret
   - Use strong database passwords
   - Enable HTTPS
   - Configure CORS appropriately

2. **Performance**:
   - Configure connection pooling
   - Enable Redis caching
   - Set up database indexes
   - Configure HPA for auto-scaling

3. **Monitoring**:
   - Integrate with Prometheus/Grafana
   - Set up distributed tracing (Jaeger/Zipkin)
   - Configure alerting

4. **Database**:
   - Set up read replicas
   - Configure partitioning for high-volume tables
   - Regular backups

## Future Extensibility

The architecture supports:

- **Event-driven expansion**: Outbox pattern ready for Kafka
- **Multi-region**: Database replication patterns
- **ML/Analytics**: Event schema designed for ML pipelines
- **Microservices**: Domains can be extracted as needed

## License

[Your License Here]


