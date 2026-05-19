# Online Course Platform
**Final Project — Pogodaev Mikhail**

Spring Boot 3.2 backend for an online course platform.

## Stack
- Java 17
- Spring Boot 3.2
- Spring Security + JWT
- Spring Data JPA + PostgreSQL
- Swagger UI (OpenAPI 3)
- Docker + Docker Compose
- MailHog (email testing)
- Lombok, MapStruct

## Entities
- User (STUDENT / INSTRUCTOR / ADMIN)
- Course
- Lesson
- Enrollment
- Review
- FileEntity

## Run with Docker
```bash
docker compose up --build
```

## Run locally
1. Start PostgreSQL on `localhost:5432`
2. Start MailHog on `localhost:1025`
3. Run:
```bash
mvn spring-boot:run
```

## Useful Links
- Swagger UI: http://localhost:8080/swagger-ui.html
- Actuator health: http://localhost:8080/actuator/health
- MailHog UI: http://localhost:8025

## API Endpoints

### Auth
- `POST /api/auth/register`
- `POST /api/auth/login`

### Users
- `GET /api/users` (ADMIN)
- `GET /api/users/{id}`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}` (ADMIN)

### Courses
- `GET /api/courses` (search, filter, pagination, sort)
- `GET /api/courses/{id}`
- `GET /api/courses/instructor/{instructorId}`
- `POST /api/courses` (INSTRUCTOR/ADMIN)
- `PUT /api/courses/{id}` (INSTRUCTOR/ADMIN)
- `DELETE /api/courses/{id}` (INSTRUCTOR/ADMIN)

### Lessons
- `GET /api/lessons`
- `GET /api/lessons/{id}`
- `GET /api/lessons/course/{courseId}`
- `POST /api/lessons` (INSTRUCTOR/ADMIN)
- `PUT /api/lessons/{id}` (INSTRUCTOR/ADMIN)
- `DELETE /api/lessons/{id}` (INSTRUCTOR/ADMIN)

### Enrollments
- `POST /api/enrollments`
- `GET /api/enrollments/my`
- `GET /api/enrollments/user/{userId}`
- `GET /api/enrollments/course/{courseId}`

### Reviews
- `POST /api/reviews`
- `GET /api/reviews/course/{courseId}`
- `DELETE /api/reviews/{id}`

### Files
- `POST /api/files/upload`
- `GET /api/files/{fileId}/download`
