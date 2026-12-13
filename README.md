# Review Moderation Backend

A RESTful backend application built using **Spring Boot, Spring Security, MongoDB, and JWT**. The project provides user authentication and protected API endpoints as the foundation for a Review Moderation Platform.

## Tech Stack

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring Web
- Spring Data MongoDB
- Spring Security
- JSON Web Token (JWT)
- BCrypt Password Hashing
- Swagger UI / OpenAPI
- MongoDB

## Project Structure

```text
review-moderation-platform/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── reviewmoderation/
│   │   │           │
│   │   │           ├── config/
│   │   │           │   └── OpenApiConfig.java
│   │   │           │
│   │   │           ├── controller/
│   │   │           │   └── UserController.java
│   │   │           │
│   │   │           ├── dto/
│   │   │           │   ├── LoginRequest.java
│   │   │           │   └── RegisterRequest.java
│   │   │           │
│   │   │           ├── model/
│   │   │           │   ├── User.java
│   │   │           │   └── UserRole.java
│   │   │           │
│   │   │           ├── repository/
│   │   │           │   └── UserRepository.java
│   │   │           │
│   │   │           ├── security/
│   │   │           │   ├── JwtAuthenticationFilter.java
│   │   │           │   ├── JwtService.java
│   │   │           │   └── SecurityConfig.java
│   │   │           │
│   │   │           ├── service/
│   │   │           │   └── UserService.java
│   │   │           │
│   │   │           └── ReviewModerationPlatformApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Implemented Features

### 1. User Authentication

- User registration.
- User login.
- Password hashing using BCrypt.
- JWT token generation.
- JWT token validation.
- Protected API endpoints.
- Stateless authentication using Spring Security.

### 2. Swagger API Documentation

Swagger UI is configured for API documentation and testing.

- Interactive API documentation.
- JWT Bearer authentication support.
- Ability to test protected endpoints using an access token.

## Authentication API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Authenticate a user and generate JWT |
| GET | `/api/auth/me` | Get the currently authenticated user's details |

### Register User

**Endpoint:** `POST /api/auth/register`

Example request:

```json
{
  "name": "Test User",
  "email": "test@example.com",
  "password": "Test@12345"
}
```

### Login

**Endpoint:** `POST /api/auth/login`

Example request:

```json
{
  "email": "test@example.com",
  "password": "Test@12345"
}
```

A successful login returns a JWT access token.

### Get Authenticated User

**Endpoint:** `GET /api/auth/me`

Requires a valid JWT Bearer token.

## Environment Configuration

The application uses environment variables to keep database connection details and JWT secrets outside the source code.

### MongoDB Configuration

Set the MongoDB connection URI:

```powershell
$env:MONGODB_URI = "mongodb://localhost:27017/review_moderation"
```

### JWT Secret Configuration

Generate a secure secret using PowerShell:

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
```

The application reads these values from `application.properties`:

```properties
spring.application.name=review-moderation-platform
spring.mongodb.uri=${MONGODB_URI}
jwt.secret=${JWT_SECRET}
```

**Important:** Never commit database credentials, JWT secrets, or other sensitive environment variables to GitHub.

## Running the Application

### Prerequisites

- Java 21 or later
- MongoDB running locally or an accessible MongoDB instance
- Git

### Steps

1. Clone the repository:

```bash
git clone https://github.com/ArulVisakan/Review-Moderation_Backend.git
```

2. Navigate to the project directory.

3. Configure the MongoDB URI and JWT secret environment variables.

4. Run the application using Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

5. The backend runs at:

```text
http://localhost:8080
```

## Swagger UI

Open the following URL after starting the application:

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

To test protected endpoints:

1. Register a user.
2. Log in using the registered credentials.
3. Copy the JWT returned by the login endpoint.
4. Click the **Authorize** button in Swagger UI.
5. Enter the token and authorize.
6. Test the protected `/api/auth/me` endpoint.

## Git Branching Strategy

The project uses feature branches to organize development.

Current authentication branch:

```text
feature/user-authentication
```

The `main` branch is kept separate from ongoing feature development.

## Development Roadmap

- [x] MongoDB configuration
- [x] User model and repository
- [x] User registration
- [x] Password hashing
- [x] User login
- [x] JWT generation and validation
- [x] Spring Security configuration
- [x] Protected authentication endpoint
- [x] Swagger UI configuration with JWT support
- [ ] Role-based authorization (USER and MODERATOR)
- [ ] Review management
- [ ] Review moderation
- [ ] User management
- [ ] Backend validation and integration testing

## Project Goal

The goal is to build a complete Review Moderation Platform backend that supports secure user authentication, role-based authorization, review submission, and moderator-driven review moderation.
