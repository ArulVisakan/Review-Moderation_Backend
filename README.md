# Review Moderation Platform – Backend

A secure REST API for managing product reviews through a role-based moderation workflow. Built using Spring Boot, Spring Security, MongoDB Atlas, and JWT authentication.

## Live Application

- **Frontend:** https://review-moderation-frontend.vercel.app/login
- **Backend:** https://review-moderation-backend.onrender.com
- **Swagger API Documentation:** https://review-moderation-backend.onrender.com/swagger-ui/index.html

## Features

### Authentication and Security
- User registration and login.
- JWT-based authentication.
- Access and refresh token support.
- BCrypt password hashing.
- Role-based authorization with USER and MODERATOR roles.
- Protected API endpoints.

### User Features
- Register and log in securely.
- Create product reviews.
- View personal reviews.
- Submit draft reviews for moderation.
- Track review statuses and moderation decisions.

### Moderator Features
- View the moderation queue.
- Access pending and flagged reviews.
- Approve or reject submitted reviews.
- Provide reasons for moderation decisions.
- Manage user and review records.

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
| JJWT | JWT token management |
| BCrypt | Password hashing |
| Maven | Build management |
| Swagger / OpenAPI | API documentation |
| Docker | Containerization |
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
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## API Endpoints

Protected endpoints require a valid JWT access token:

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
| POST | `/api/reviews/{id}/submit` | Submit for moderation |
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

The application reads configuration from `application.properties` and operating-system environment variables.

Configure the following variables before starting the application:

| Variable | Purpose |
|---|---|
| `MONGODB_URI` | MongoDB connection string (if using the URI override) |
| `DB_PASSWORD` | MongoDB password used by the configured URI fallback |
| `MONGODB_DB` | Database name |
| `JWT_SECRET` | Secret used for JWT signing |

For Windows PowerShell, configure them as follows:

```powershell
$env:DB_PASSWORD="your_mongodb_password"
$env:MONGODB_DB="review_moderation"
$env:JWT_SECRET="your_base64_encoded_jwt_secret"
```

If you use a complete MongoDB connection URI instead of the configured fallback:

```powershell
$env:MONGODB_URI="your_mongodb_connection_uri"
```

Use the variable required by your actual `application.properties` configuration. Do not publish real credentials, MongoDB URIs, or JWT secrets.

### 3. Run the application

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

### 4. Access the application

- API Base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Environment Configuration

Production environment variables are configured in the Render dashboard.

The deployed application uses MongoDB Atlas for persistent data storage and a JWT secret for token signing.

The frontend origin is configured through:

```properties
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173,https://review-moderation-frontend.vercel.app
```

This value is configured as an environment variable on the deployment platform.

## Deployment

The backend is deployed on **Render** using Docker and connects to MongoDB Atlas.

- Docker is used to build and run the backend.
- Environment variables provide deployment-specific configuration.
- MongoDB Atlas stores application data.
- Render hosts the production REST API.

## Application Workflow

```text
USER Registration / Login
          |
          v
      Create Review
          |
          v
   Submit for Moderation
          |
          v
     Moderator Queue
          |
       /     \
      v       v
   Approve   Reject
      |       |
      v       v
  APPROVED  REJECTED
          |
          v
 USER Views Final Status
```

## Security Notes

- Passwords are hashed using BCrypt.
- Protected endpoints require JWT authentication.
- Role-based access controls restrict moderator operations.
- Database credentials and JWT secrets must remain private.
- Never commit production `.env` files or secrets to GitHub.
- Moderator accounts should be provisioned through controlled administrative configuration.

## Author

**Arul Visakan**

GitHub: https://github.com/ArulVisakan

## License

This project was developed for educational and full-stack development purposes.
