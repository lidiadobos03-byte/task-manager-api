# Task Manager API

A REST API for managing tasks, built with Java 17, Spring Boot, JPA, and H2.

This project is structured like a real backend application, with layered architecture, request validation, flexible filtering, consistent error handling, integration tests, and interactive API documentation.

## Features

- CRUD operations for tasks
- Task status workflow with `TODO`, `IN_PROGRESS`, and `DONE`
- Priority levels with `LOW`, `MEDIUM`, and `HIGH`
- Filtering by status, priority, overdue flag, and text search
- Dedicated endpoint for marking a task as completed
- Summary endpoint with counts and completion rate
- Input validation for request payloads
- Consistent JSON error responses
- Seed data loaded automatically at startup
- Swagger UI for interactive API exploration
- Integration tests covering the main API flows

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Validation
- H2 Database
- springdoc OpenAPI / Swagger UI
- Maven
- JUnit 5 + MockMvc

## Project Structure

```text
src/
  main/
    java/com/lidiadobos/taskmanager/
      common/
      config/
      task/
    resources/
  test/
    java/com/lidiadobos/taskmanager/
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /tasks | Retrieve tasks with optional filters |
| GET | /tasks/{id} | Retrieve a single task by id |
| GET | /tasks/summary | Retrieve task counts and completion rate |
| POST | /tasks | Create a new task |
| PUT | /tasks/{id} | Update an existing task |
| PATCH | /tasks/{id}/status | Change the status of a task |
| POST | /tasks/{id}/complete | Mark a task as completed |
| DELETE | /tasks/{id} | Delete a task |

## Query Parameters

`GET /tasks` supports:

- `status`: `TODO`, `IN_PROGRESS`, `DONE`
- `priority`: `LOW`, `MEDIUM`, `HIGH`
- `overdue`: `true` or `false`
- `search`: matches text in the task title or description

## Sample Request

```json
{
  "title": "Prepare Spring Boot portfolio demo",
  "description": "Record the main talking points for the interview walkthrough.",
  "status": "IN_PROGRESS",
  "priority": "HIGH",
  "dueDate": "2026-03-28"
}
```

## Sample Error Response

```json
{
  "timestamp": "2026-03-24T17:40:12.115263Z",
  "status": 404,
  "error": "Not Found",
  "message": "Task with id 99 was not found.",
  "path": "/tasks/99"
}
```

## Run Locally

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

If you want the H2 console locally, start the app with:

```bash
H2_CONSOLE_ENABLED=true mvn spring-boot:run
```

## Interactive Documentation

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Database Console

- H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:taskdb`
- Username: `sa`
- Password: empty

## Run Tests

```bash
mvn test
```

## Run With Docker

Build the image:

```bash
docker build -t task-manager-api .
```

Run the container:

```bash
docker run -p 8080:8080 task-manager-api
```

## Deploy On Render

One-click deploy:

[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/lidiadobos03-byte/task-manager-api)

Render can deploy this repo directly from GitHub using the included `render.yaml` and `Dockerfile`.

## GitHub And CI

- GitHub Actions workflow is included in `.github/workflows/ci.yml`
- Each push and pull request runs `mvn test`
- The project is ready to be pushed as a clean portfolio repository

Suggested GitHub repository description:

`Spring Boot REST API for task management with filtering, validation, Swagger, H2, and integration tests.`

Suggested GitHub topics:

`java`, `spring-boot`, `rest-api`, `spring-data-jpa`, `h2`, `swagger`, `junit`, `maven`

## Deployment Notes

- The app reads the runtime port from the `PORT` environment variable
- A Dockerfile is included, so the project can be deployed on any Docker-friendly platform
- A `render.yaml` blueprint is included for Render deployment
- The database is in-memory H2, which is perfect for demos and interviews but not for production persistence

## Interview Prep

- A short interview walkthrough is available in `INTERVIEW_NOTES.md`

## Useful cURL Commands

Create a task:

```bash
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Prepare demo","description":"Summarise project architecture.","status":"TODO","priority":"HIGH","dueDate":"2026-03-28"}'
```

Filter overdue tasks:

```bash
curl "http://localhost:8080/tasks?overdue=true"
```

Mark a task as completed:

```bash
curl -X POST http://localhost:8080/tasks/1/complete
```

Get summary:

```bash
curl http://localhost:8080/tasks/summary
```

## Notes

- The database is in-memory, so data resets when the application stops.
- Sample tasks are inserted automatically from `import.sql` on startup.
- The H2 console is disabled by default for safer cloud deployment.
