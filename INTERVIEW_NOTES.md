# Task Manager API Interview Notes

## 30-Second Pitch

This project is a Spring Boot REST API for task management. I built it with a layered architecture, request validation, JPA, H2, Swagger documentation, and integration tests. I also added filtering, summary metrics, and task completion flows so it feels closer to a real backend product than a basic CRUD demo.

## What To Highlight

- Clean separation between controller, service, repository, and domain models
- Input validation with clear error responses
- Query filtering by status, priority, overdue flag, and text search
- Dedicated business actions such as `completeTask` and `updateStatus`
- Integration tests covering the main API flows
- Docker and GitHub Actions so the project is easy to run and verify

## Suggested Demo Flow

1. Open Swagger UI and show the available endpoints.
2. Create a task with a deadline and high priority.
3. Filter tasks by `status=IN_PROGRESS` or `overdue=true`.
4. Call `/tasks/summary` to show aggregated metrics.
5. Mark a task as completed and explain how the completion timestamp is handled.
6. Mention that tests run automatically in CI.

## Trade-Offs To Mention

- H2 keeps setup simple and makes the project easy to run locally.
- For production, I would swap H2 for PostgreSQL and use Flyway for schema migrations.
- Authentication is not included because the goal here was to demonstrate API design, validation, testing, and maintainable backend structure.

## Good Follow-Up Answer

If I had more time, I would add pagination, sorting, authentication, PostgreSQL, and container deployment to a live environment.
