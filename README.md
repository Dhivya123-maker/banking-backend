# Banking Application - Backend

Spring Boot REST API for banking application.

## Features
- JWT Authentication
- 13+ Banking Features
- Oracle Database Integration
- RESTful APIs
- Docker Support

## Tech Stack
- Java 21
- Spring Boot 3.x
- Oracle Database 21c
- Maven
- Docker

## Setup

### Local Development
```bash
mvn spring-boot:run
```

### Docker
```bash
docker build -t banking-backend .
docker run -p 8080:8080 banking-backend
```

## API Endpoints
- POST `/api/auth/login` - User login
- POST `/api/auth/register` - User registration
- GET `/api/transactions/history` - Transaction history
- POST `/api/send-money` - Send money
- And 20+ more endpoints...

## Environment Variables
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`
