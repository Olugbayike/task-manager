# Task Manager

A secure task management REST API built with **Java and Spring Boot**. The application allows users to manage their tasks, organise priorities, track deadlines and monitor task progress.

The system implements user authentication and authorisation using Spring Security and JSON Web Tokens (JWT), ensuring that users can only access and manage their own tasks.

## Features

### Task Management
- Create, retrieve, update and delete tasks.
- Assign priorities to tasks.
- Track task progress using task statuses.
- Set task due dates.
- Filter tasks by status and priority.
- Sort tasks using supported fields.
- Paginate task results.

### Authentication and Authorisation
- User registration and login.
- Password hashing using BCrypt.
- JWT-based authentication.
- Short-lived access tokens.
- Long-lived refresh tokens.
- Refresh token rotation.
- Refresh token revocation on logout.
- User-specific task access control.

### API and Documentation
- RESTful API architecture.
- Request validation.
- Centralised exception handling.
- Structured API error responses.
- Interactive API documentation using OpenAPI and Scalar.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Security | Authentication and authorisation |
| Spring Data JPA | Database access |
| PostgreSQL | Relational database |
| JWT (JJWT) | Token-based authentication |
| BCrypt | Password hashing |
| Maven | Dependency management and build automation |
| JUnit 5 | Testing |
| Mockito | Unit testing and mocking |
| MockMvc | Controller testing |
| Testcontainers | Database integration testing |
| OpenAPI / Scalar | API documentation |

## Architecture

The application follows a layered architecture:

```text
Client
  |
  v
Controller Layer
  |
  v
Service Layer
  |
  v
Repository Layer
  |
  v
PostgreSQL Database
```

Spring Security handles authentication and authorisation before protected requests reach the application controllers.

## Getting Started

### Prerequisites

Ensure you have the following installed:

- Java 21 or later.
- Maven.
- PostgreSQL.
- Git.

### 1. Clone the repository

```bash
git clone https://github.com/Olugbayike/task-manager.git
cd task-manager
```

### 2. Configure the database

Create a PostgreSQL database for the application.

For example:

```sql
CREATE DATABASE task_manager;
```

### 3. Configure application properties

Configure your database connection and JWT settings in `application.properties` or `application.yml`.

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/task_manager
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

security.jwt.secret-key=${JWT_SECRET_KEY}
security.jwt.expiration-time=${JWT_EXPIRATION_TIME}
```

Configure the refresh token expiration according to the property name used in your application.

**Important:** Keep database credentials and JWT signing secrets outside version control. Use environment variables or an appropriate secrets manager.

### 4. Run the application

Using Maven:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

The application should now be available at:

```text
http://localhost:8080
```

## API Endpoints

The API uses `/v1` as its base version.

### Authentication

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/v1/auth/register` | Register a new user | Public |
| POST | `/v1/auth/login` | Authenticate a user | Public |
| POST | `/v1/auth/refresh` | Refresh authentication tokens | Public |
| POST | `/v1/auth/logout` | Revoke a refresh token | Public |

### Tasks

| Method | Endpoint | Description |
|---|---|---|
| GET | `/v1/tasks` | Retrieve tasks |
| GET | `/v1/tasks/{id}` | Retrieve a specific task |
| POST | `/v1/tasks` | Create a task |
| PATCH | `/v1/tasks/{id}` | Update a task |
| DELETE | `/v1/tasks/{id}` | Delete a task |

Task endpoints require a valid access token.

Additional query parameters support pagination, filtering and sorting.

## Authentication Flow

The application uses a combination of JWT access tokens and opaque refresh tokens.

1. A user registers or logs in.
2. The backend returns an access token and a refresh token.
3. The access token is included in the `Authorization` header when accessing protected endpoints.
4. When the access token expires, the client submits the refresh token to obtain a new pair of tokens.
5. The backend validates the refresh token, revokes it and issues a replacement.
6. When the user logs out, the refresh token is revoked.

Example authenticated request:

```http
GET /v1/tasks
Authorization: Bearer <access-token>
```

Example token refresh request:

```http
POST /v1/auth/refresh
Content-Type: application/json

{
    "refreshToken": "<refresh-token>"
}
```

Refresh tokens are hashed before being stored in the database. The original token is returned to the client but is not stored as plaintext.

## Testing

The project includes different levels of automated testing:

- **Unit tests:** Test service-layer business logic using JUnit and Mockito.
- **Controller tests:** Test HTTP endpoints, request validation and response handling using MockMvc.
- **Integration tests:** Test database interactions and application behaviour using PostgreSQL and Testcontainers.

Run the test suite using:

```bash
./mvnw test
```

On Windows:

```bash
mvnw.cmd test
```

## API Documentation

The API is documented using OpenAPI and Scalar.

Once the application is running, access the interactive API documentation at:

```text
http://localhost:8080/scalar
```

Replace the placeholder with the actual documentation route configured in the application.

## Security Considerations

- Passwords are hashed using BCrypt before storage.
- Access tokens are signed and validated by the backend.
- Refresh tokens are stored as SHA-256 hashes.
- Refresh tokens are rotated when used.
- Revoked and expired refresh tokens cannot be reused.
- Users can only access tasks associated with their accounts.
- Sensitive application configuration should not be committed to version control.

## Future Improvements

Potential enhancements include:

- React and TypeScript frontend.
- Improved refresh-token handling using secure HttpOnly cookies.
- Email verification and password reset.
- Access-token revocation and session management.
- Task sharing and collaboration.
- Task reminders and notifications.
- Deployment and CI/CD automation.

## License

This project is currently available under the terms of the license specified in the repository.

[//]: # (If no license has been selected, please contact the repository owner regarding usage and distribution.)