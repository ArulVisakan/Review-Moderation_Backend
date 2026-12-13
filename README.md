# Review Moderation Backend

A secure backend authentication system for a Review Moderation Platform, built using **Spring Boot, Spring Security, MongoDB, and JSON Web Tokens (JWT)**.

The application provides user registration, login, password encryption, and token-based authentication to protect backend endpoints.

## Project Overview

The Review Moderation Backend is designed to provide the authentication foundation for a Review Moderation Platform.

Users can create accounts, log in using their credentials, and access protected endpoints using JWT authentication.

The application uses MongoDB to store user information, BCrypt to securely hash passwords, and Spring Security to manage authentication and authorization at the request level.

## Features

- User Registration
- User Login
- Password Hashing using BCrypt
- JWT Token Generation
- JWT Token Validation
- Stateless Authentication
- Protected REST API Endpoints
- Authentication Status Verification
- User Role Assignment
- Unauthorized Request Handling

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot 4.2.0 | Backend application framework |
| Spring Web | REST API development |
| Spring Security | Application security |
| Spring Data MongoDB | Database integration |
| MongoDB | NoSQL database |
| JWT (JJWT 0.13.0) | Token-based authentication |
| BCrypt | Password hashing |
| Maven | Dependency management and build tool |

## Project Structure

```text
Review-Moderation-Backend/
│
├── .mvn/
│   └── wrapper/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── reviewmoderation/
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
├── .gitattributes
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Application Architecture

The application follows a layered architecture.

### 1. Controller Layer

Handles incoming HTTP requests and returns appropriate HTTP responses.

- `UserController.java`

### 2. Service Layer

Contains the business logic for user registration, login, password verification, and authentication-related operations.

- `UserService.java`

### 3. Repository Layer

Communicates with MongoDB to store and retrieve user information.

- `UserRepository.java`

### 4. Model Layer

Defines the user data structure and available user roles.

- `User.java`
- `UserRole.java`

### 5. DTO Layer

Defines the request objects used by authentication APIs.

- `RegisterRequest.java`
- `LoginRequest.java`

### 6. Security Layer

Handles JWT generation, validation, request filtering, and Spring Security configuration.

- `JwtService.java`
- `JwtAuthenticationFilter.java`
- `SecurityConfig.java`

## Authentication Workflow

The application uses JWT-based stateless authentication.

### User Registration

1. The user submits registration details.
2. The controller receives the request.
3. The service checks and processes the user information.
4. The password is hashed using BCrypt.
5. The user information is stored in MongoDB.
6. A successful registration response is returned.

### User Login

1. The user submits their email and password.
2. The service retrieves the user from MongoDB.
3. The submitted password is verified against the stored BCrypt hash.
4. If the credentials are valid, a JWT is generated.
5. The token is returned to the client.

### JWT Authentication

1. The client sends the JWT in the Authorization header.
2. The JWT authentication filter intercepts the request.
3. The token is validated using the JWT service.
4. If valid, the user's authentication information is added to the Spring Security context.
5. The protected endpoint is accessed.

### Authentication Flow

```text
       Client
          |
          v
    User Registration
          |
          v
      MongoDB
          |
          v
       User Login
          |
          v
   Verify Credentials
          |
          v
     Generate JWT
          |
          v
   Return JWT Token
          |
          v
  Client Sends JWT Token
          |
          v
 JWT Authentication Filter
          |
          v
    Validate JWT Token
          |
     +----+----+
     |         |
   Valid     Invalid
     |         |
     v         v
 Protected   HTTP 401
 Endpoint    Unauthorized
```

## REST API Endpoints

Base URL:

```text
http://localhost:8080
```

### 1. User Registration

**Endpoint:** `/api/auth/register`

**Method:** `POST`

**Access:** Public

Registers a new user in the application.

Example request:

```json
{
  "name": "Test User",
  "email": "test@example.com",
  "password": "Test@12345"
}
```

Example successful response:

```json
{
  "message": "User registered successfully"
}
```

### 2. User Login

**Endpoint:** `/api/auth/login`

**Method:** `POST`

**Access:** Public

Authenticates an existing user and generates a JWT token.

Example request:

```json
{
  "email": "test@example.com",
  "password": "Test@12345"
}
```

Example successful response:

```json
{
  "message": "Login successful",
  "token": "<JWT_TOKEN>"
}
```

### 3. Get Current Authenticated User

**Endpoint:** `/api/auth/me`

**Method:** `GET`

**Access:** Protected

Returns the currently authenticated user's information.

Request header:

```http
Authorization: Bearer <JWT_TOKEN>
```

Example successful response:

```json
{
  "message": "Authenticated successfully",
  "email": "test@example.com",
  "role": [
    {
      "authority": "ROLE_USER"
    }
  ]
}
```

### HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 OK | Request successful |
| 201 Created | Resource created, where applicable |
| 401 Unauthorized | Missing or invalid authentication |
| 409 Conflict | Registration conflict or registration error |

## Database Configuration

The application uses MongoDB as its database.

The database connection is configured through an environment variable instead of storing database credentials directly in the source code.

Example local MongoDB configuration:

```text
mongodb://localhost:27017/review_moderation
```

The application uses the following database:

```text
Database: review_moderation
```

User information is stored in MongoDB through Spring Data MongoDB repositories.

## Environment Variables

The application requires the following environment variables:

| Variable | Description |
|---|---|
| `MONGODB_URI` | MongoDB connection string |
| `JWT_SECRET` | Secret key used for JWT signing and validation |

These values should not be committed to GitHub.

## Installation and Setup

### Prerequisites

Install the following:

- Java 21 or later
- MongoDB Community Server or an accessible MongoDB instance
- Git
- Visual Studio Code or IntelliJ IDEA

### Step 1: Clone the Repository

```bash
git clone https://github.com/ArulVisakan/Review-Moderation_Backend.git
```

### Step 2: Navigate to the Project

```bash
cd Review-Moderation_Backend
```

### Step 3: Configure Environment Variables

For Windows PowerShell, configure the MongoDB connection:

```powershell
$env:MONGODB_URI = "mongodb://localhost:27017/review_moderation"
```

Generate a secure JWT secret:

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Keep the same JWT secret while you want previously issued tokens to remain valid.

For a MongoDB Atlas connection, use your Atlas connection string as the value of `MONGODB_URI`.

### Step 4: Run the Application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, on Linux or macOS:

```bash
./mvnw spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

## Running Tests

Execute the following command to clean, compile, and run the project's tests:

**Windows:**

```powershell
.\mvnw.cmd clean test
```

**Linux/macOS:**

```bash
./mvnw clean test
```

To package the application:

```powershell
.\mvnw.cmd clean package
```

## Security Implementation

The application implements the following security mechanisms:

- BCrypt password hashing to avoid storing plain-text passwords.
- JWT-based authentication for protected API requests.
- HMAC-based JWT signing and signature validation.
- Stateless session management.
- Spring Security request authorization.
- Environment-based configuration for sensitive values.
- HTTP 401 responses for unauthenticated requests.

JWT tokens are configured with a 24-hour expiration period.

## GitHub Repository

**Repository:** [Review-Moderation_Backend](https://github.com/ArulVisakan/Review-Moderation_Backend)

**Current Development Branch:**

```text
feature/user-authentication
```

## Project Scope

The current implementation focuses on the authentication foundation of the Review Moderation Platform.

Implemented functionality:

- User registration
- User login
- Password hashing
- JWT generation and validation
- Protected API access
- Current authenticated user endpoint

Review submission, review moderation, and other platform features are outside the scope of this authentication implementation.

## Future Enhancements

Potential future improvements include:

- Role-based access control for different user types.
- User profile management.
- Refresh token implementation.
- Input validation and improved exception handling.
- Review management APIs.
- Moderator-specific APIs.
- Integration with a frontend application.

## Author

**Arul Visakan**

BE Computer Science and Engineering

GitHub: [@ArulVisakan](https://github.com/ArulVisakan)

---

*Developed as part of a backend development project using Java Spring Boot and MongoDB.*
