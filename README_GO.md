# Workout App Backend - Go Implementation

Production-grade, scalable Go backend for a global Workout & Fitness platform.

## Tech Stack

- **Language**: Go 1.21+
- **Framework**: Gin (HTTP web framework)
- **Database**: PostgreSQL with GORM
- **Cache**: Redis
- **Authentication**: JWT
- **Documentation**: Swagger/OpenAPI

## Project Structure

```
.
├── main.go                 # Application entry point
├── go.mod                  # Go module dependencies
├── internal/
│   ├── config/            # Configuration management
│   ├── database/           # Database connections (PostgreSQL, Redis)
│   ├── server/             # HTTP server setup
│   ├── router/            # Route definitions
│   ├── common/            # Shared utilities
│   │   ├── entity/        # Base entities
│   │   ├── errors/        # Error handling
│   │   └── middleware/    # HTTP middleware
│   ├── domain/            # Business domains
│   │   └── identity/      # Identity & Access domain
│   │       ├── model/     # Domain models
│   │       ├── dto/       # Data transfer objects
│   │       ├── repository/# Data access layer
│   │       └── service/   # Business logic
│   └── api/               # API handlers
│       └── v1/            # API version 1
│           └── auth/      # Auth handlers
```

## Prerequisites

- Go 1.21 or higher
- PostgreSQL 15+
- Redis 7+
- Make (optional, for convenience commands)

## Setup

### 1. Install Dependencies

```bash
go mod download
```

### 2. Database Setup

Create PostgreSQL database:

```bash
createdb workoutapp
```

Or using psql:

```sql
CREATE DATABASE workoutapp;
CREATE USER workoutapp WITH PASSWORD 'workoutapp';
GRANT ALL PRIVILEGES ON DATABASE workoutapp TO workoutapp;
```

### 3. Environment Variables

Create a `.env` file or set environment variables:

```bash
export DATABASE_HOST=localhost
export DATABASE_PORT=5432
export DATABASE_USERNAME=workoutapp
export DATABASE_PASSWORD=workoutapp
export DATABASE_NAME=workoutapp

export REDIS_HOST=localhost
export REDIS_PORT=6379

export JWT_SECRET=your-super-secret-jwt-key-minimum-32-characters-long
export SERVER_PORT=8080
export ENVIRONMENT=dev
```

### 4. Run Database Migrations

GORM will auto-migrate on first run. For production, use golang-migrate:

```bash
# Install golang-migrate
go install -tags 'postgres' github.com/golang-migrate/migrate/v4/cmd/migrate@latest

# Run migrations
migrate -path migrations -database "postgres://workoutapp:workoutapp@localhost:5432/workoutapp?sslmode=disable" up
```

### 5. Run the Application

```bash
go run main.go
```

Or build and run:

```bash
go build -o workoutapp-backend
./workoutapp-backend
```

## API Endpoints

### Authentication

- `POST /api/v1/auth/signup` - User registration
- `POST /api/v1/auth/login` - User login
- `POST /api/v1/auth/refresh` - Refresh access token
- `POST /api/v1/auth/logout` - Logout

### Health Check

- `GET /actuator/health` - Health check endpoint

## Example Usage

### Signup

```bash
curl -X POST http://localhost:8080/api/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

### Access Protected Endpoint

```bash
curl -X GET http://localhost:8080/api/v1/protected \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

## Development

### Run Tests

```bash
go test ./...
```

### Build for Production

```bash
go build -ldflags="-w -s" -o workoutapp-backend
```

### Docker

```bash
docker build -t workoutapp-backend .
docker run -p 8080:8080 workoutapp-backend
```

## Architecture

This Go implementation follows Clean Architecture principles:

- **Domain Layer**: Business logic and entities
- **Repository Layer**: Data access abstraction
- **Service Layer**: Business logic orchestration
- **Handler Layer**: HTTP request/response handling

## Features

- ✅ JWT Authentication with refresh tokens
- ✅ Role-based access control
- ✅ Rate limiting
- ✅ Error handling middleware
- ✅ Database migrations
- ✅ Redis caching
- ✅ Structured logging
- ✅ Health checks

## Next Steps

The following domains need to be implemented (following the same pattern as identity):

- User Profile
- Exercises Catalog
- Workout Programs
- Workout Sessions
- Tracking & Metrics
- Goals & Streaks
- Nutrition
- Notifications
- Admin & Moderation
- Analytics Events
- Public APIs

## License

[Your License Here]


