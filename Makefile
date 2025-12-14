.PHONY: run build test clean migrate-up migrate-down docker-build docker-run

# Run the application
run:
	go run main.go

# Build the application
build:
	go build -o workoutapp-backend main.go

# Run tests
test:
	go test ./...

# Clean build artifacts
clean:
	rm -f workoutapp-backend

# Database migrations
migrate-up:
	migrate -path migrations -database "postgres://workoutapp:workoutapp@localhost:5432/workoutapp?sslmode=disable" up

migrate-down:
	migrate -path migrations -database "postgres://workoutapp:workoutapp@localhost:5432/workoutapp?sslmode=disable" down

# Docker commands
docker-build:
	docker build -t workoutapp-backend .

docker-run:
	docker run -p 8080:8080 workoutapp-backend

# Install dependencies
deps:
	go mod download
	go mod tidy

# Format code
fmt:
	go fmt ./...

# Lint code
lint:
	golangci-lint run


