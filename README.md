# Review Moderation Backend

A RESTful backend built with **Spring Boot 4.2.0, Spring Security, MongoDB Atlas, and JWT (Bearer + Refresh Token)**. It provides user authentication, role-based authorization (`USER` and `MODERATOR`), user management, and a full review submission and moderation workflow.

## Tech Stack

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring Web MVC & Jakarta Validation
- Spring Data MongoDB
- Spring Security & BCrypt Password Hashing
- JSON Web Token (`jjwt` 0.13.0 — Access & Refresh tokens)
- Swagger UI / OpenAPI (`springdoc-openapi-starter-webmvc-ui`)

## MongoDB Atlas & Environment Setup

The application is pre-configured in [application.properties](src/main/resources/application.properties) to connect to your MongoDB Atlas cluster:

```properties
spring.mongodb.uri=${MONGODB_URI:mongodb+srv://arulvisakan0224_db_user:${DB_PASSWORD:}@placement.pbngqeb.mongodb.net/${MONGODB_DB:review_moderation}?retryWrites=true&w=majority&appName=placement}
```

### Option 1 — Local `.env` file (recommended, gitignored)

Copy [.env.example](.env.example) to `.env` in the project root and set your password:

```properties
DB_PASSWORD=your_real_mongodb_atlas_password
MONGODB_DB=review_moderation
```

### Option 2 — PowerShell environment variables

```powershell
$env:DB_PASSWORD = "your_real_mongodb_atlas_password"
$env:JWT_SECRET = "your_base64_256bit_secret"
```

> **Important:** `.env` and `application-local.properties` are gitignored. Never commit database passwords or production JWT secrets to GitHub.

## Running the Backend

```powershell
mvn spring-boot:run
```

- **API Base URL:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

On first startup (when no `MODERATOR` exists in MongoDB), `ModeratorInitializer` seeds a default moderator account:
- Email: `moderator@reviewmoderation.test` (override with `MODERATOR_EMAIL`)
- Password: `Moderator@123` (override with `MODERATOR_PASSWORD`)

## API Endpoints

All responses use the standard envelopes:
- **Success:** `{ "success": true, "message": "...", "data": ..., "timestamp": "..." }`
- **Error:** `{ "success": false, "message": "...", "status": 400, "path": "...", "timestamp": "...", "errors": { ... } }`

### Authentication (`/api/auth`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new `USER` and receive access + refresh JWTs |
| POST | `/api/auth/login` | Public | Authenticate user and receive access + refresh JWTs |
| POST | `/api/auth/refresh` | Public | Exchange a valid `REFRESH` token for new tokens |
| GET | `/api/auth/me` | Authenticated | Get currently authenticated user's profile |

### User Management (`/api/users`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/users/me` | Authenticated | Get current user's profile |
| GET | `/api/users` | `MODERATOR` | Paginated list of users |
| POST | `/api/users` | `MODERATOR` | Create a `USER` or `MODERATOR` |
| GET | `/api/users/{id}` | `MODERATOR` | Get user by ID |
| PUT | `/api/users/{id}` | `MODERATOR` | Update user's name and email |
| PUT | `/api/users/{id}/role` | `MODERATOR` | Update user's role (`USER` / `MODERATOR`) |
| PATCH | `/api/users/{id}/active` | `MODERATOR` | Activate or deactivate a user |

### Review Management (`/api/reviews`)

Lifecycle: `DRAFT` → `PENDING` → (`FLAGGED`) → `APPROVED` / `REJECTED` → `archived` (with `deleted` soft-delete and embedded moderation `history`).

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/reviews/public` | Public | List approved, non-archived reviews (filterable by `category`, `rating`, `query`) |
| POST | `/api/reviews` | Authenticated | Create a new `DRAFT` review |
| GET | `/api/reviews` | Authenticated | Search/filter reviews (`USER` sees own; `MODERATOR` sees all non-deleted) |
| GET | `/api/reviews/my` | Authenticated | Get logged-in user's reviews |
| GET | `/api/reviews/by-user/{userId}` | Owner / `MODERATOR` | Get reviews created by a user |
| GET | `/api/reviews/{id}` | Owner / `MODERATOR` / Public if `APPROVED` | Get single review |
| PUT | `/api/reviews/{id}` | Creator | Update a `DRAFT` review |
| POST | `/api/reviews/{id}/submit` | Creator | Submit a `DRAFT` review (`PENDING`) |
| POST | `/api/reviews/{id}/flag` | Authenticated | Flag a `PENDING` or `APPROVED` review (`FLAGGED`) |
| DELETE | `/api/reviews/{id}` | Creator (`DRAFT`) / `MODERATOR` | Soft-delete a review |

### Moderation (`/api/moderation` — `MODERATOR` only)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/moderation/dashboard` | `MODERATOR` | User & review status counts + recent users |
| GET | `/api/moderation/queue` | `MODERATOR` | Paginated `PENDING` and `FLAGGED` reviews |
| PATCH | `/api/moderation/reviews/{id}/assign/{moderatorId}` | `MODERATOR` | Assign a review to a moderator |
| POST | `/api/moderation/reviews/{id}/approve` | `MODERATOR` | Approve a `PENDING` or `FLAGGED` review |
| POST | `/api/moderation/reviews/{id}/reject` | `MODERATOR` | Reject a `PENDING` or `FLAGGED` review (requires `reason`) |
| POST | `/api/moderation/reviews/{id}/archive` | `MODERATOR` | Archive an `APPROVED` or `REJECTED` review |

## Development Roadmap

- [x] MongoDB Atlas configuration
- [x] User model and repository
- [x] User registration & login with BCrypt + `AuthenticationManager`
- [x] Access & Refresh JWT generation and per-request MongoDB validation
- [x] Spring Security configuration & `GlobalExceptionHandler`
- [x] Swagger UI configuration with Bearer JWT support
- [x] Role-based authorization (`USER` and `MODERATOR`)
- [x] Review management (CRUD, submit, flag, search, soft delete)
- [x] Review moderation (queue, assign, approve, reject, archive, audit history, dashboard)
- [x] User management (list, create, update, role change, activate/deactivate)
- [x] Backend validation and unit/MockMvc tests
