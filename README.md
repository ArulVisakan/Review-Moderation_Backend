# Review Moderation Platform – Backend

A secure REST API for managing product reviews through a role-based moderation workflow. Built with Spring Boot, Spring Security, MongoDB Atlas, and JWT authentication.

The backend supports user registration, login, review submission, review management, and moderator approval or rejection.

## Live Application

- **Frontend:** https://review-moderation-frontend.vercel.app/login
- **Backend:** https://review-moderation-backend.onrender.com
- **Swagger API Documentation:** https://review-moderation-backend.onrender.com/swagger-ui/index.html

## Features

### Authentication and Security
- User registration and login.
- JWT-based authentication using access and refresh tokens.
- BCrypt password hashing.
- Role-based authorization with `USER` and `MODERATOR` roles.
- Protected API endpoints.
- Token refresh support.

### User Features
- Register and log in securely.
- Create product reviews.
- View personal reviews.
- Submit draft reviews for moderation.
- Track review statuses and moderation decisions.

### Moderator Features
- View the moderation dashboard.
- Access pending and flagged reviews.
- Approve or reject submitted reviews.
- Provide reasons for moderation decisions.
- Manage users and review records.

### Review Management
- Review lifecycle: `DRAFT → PENDING → APPROVED / REJECTED`.
- Review validation.
- Review search and filtering.
- Soft deletion and moderation history.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring Web MVC | REST API development |
| Spring Security | Authentication and authorization |
| Spring Data MongoDB | Database integration |
| MongoDB Atlas | Cloud database |
| JWT (JJWT 0.13.0) | Token-based authentication |
| BCrypt | Password hashing |
| Maven | Build and dependency management |
| Swagger / OpenAPI | API documentation |
| Docker | Deployment |
| Render | Backend hosting |

## Project Structure

```text
Review-Moderation_Backend/
├── src/
│   ├── main/
│   │   ├── java/com/reviewmoderation/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── .env.example
├── .gitignore
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## API Endpoints

All protected endpoints require a valid JWT access token in the Authorization header:

```http
Authorization: Bearer <access_token>
```

### Authentication – `/api/auth`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new USER |
| POST | `/api/auth/login` | Authenticate and obtain tokens |
| POST | `/api/auth/refresh` | Refresh authentication tokens |
| GET | `/api/auth/me` | Get authenticated user details |

### User Management – `/api/users`

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/users/me` | Authenticated |
| GET | `/api/users` | MODERATOR |
| POST | `/api/users` | MODERATOR |
| GET | `/api/users/{id}` | MODERATOR |
| PUT | `/api/users/{id}` | MODERATOR |
| PUT | `/api/users/{id}/role` | MODERATOR |
| PATCH | `/api/users/{id}/active` | MODERATOR |

### Review Management – `/api/reviews`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reviews/public` | View public approved reviews |
| POST | `/api/reviews` | Create a review |
| GET | `/api/reviews` | Search and filter reviews |
| GET | `/api/reviews/my` | View personal reviews |
| GET | `/api/reviews/by-user/{userId}` | View reviews by user |
| GET | `/api/reviews/{id}` | Get a review |
| PUT | `/api/reviews/{id}` | Update a draft review |
| POST | `/api/reviews/{id}/submit` | Submit a review for moderation |
| POST | `/api/reviews/{id}/flag` | Flag a review |
| DELETE | `/api/reviews/{id}` | Soft-delete a review |

### Moderation – `/api/moderation`

Moderator access is required.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/moderation/dashboard` | View moderation dashboard |
| GET | `/api/moderation/queue` | View pending and flagged reviews |
| PATCH | `/api/moderation/reviews/{id}/assign/{moderatorId}` | Assign a review |
| POST | `/api/moderation/reviews/{id}/approve` | Approve a review |
| POST | `/api/moderation/reviews/{id}/reject` | Reject a review |
| POST | `/api/moderation/reviews/{id}/archive` | Archive a review |

## Local Setup

### Prerequisites

- Java 21 or later
- MongoDB Atlas account
- Git
- Internet connection

### 1. Clone the repository

```powershell
git clone https://github.com/ArulVisakan/Review-Moderation_Backend.git
cd Review-Moderation_Backend
```

### 2. Configure environment variables

Copy `.env.example` to `.env` and configure your MongoDB Atlas credentials.

Example:

```properties
DB_PASSWORD=your_mongodb_atlas_password
MONGODB_DB=review_moderation
JWT_SECRET=your_base64_encoded_256_bit_secret
```

Alternatively, configure the variables in PowerShell:

```powershell
$env:DB_PASSWORD="your_mongodb_atlas_password"
$env:MONGODB_DB="review_moderation"
$env:JWT_SECRET="your_base64_encoded_256_bit_secret"
```

Use your own MongoDB Atlas credentials and a secure JWT secret. Never commit `.env` or production secrets to GitHub.

### 3. Run the application

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

### 4. Access the application

- API Base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Deployment

The backend is deployed on **Render** using Docker and connects to MongoDB Atlas.

Production configuration is supplied through environment variables rather than committing sensitive credentials to the repository.

## Security Notes

- Passwords are hashed using BCrypt.
- Protected endpoints require JWT authentication
