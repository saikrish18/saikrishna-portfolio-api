# saikrishna-portfolio-api

Spring Boot backend for the [saikrishna.dev](https://saikrishna.dev) portfolio CMS. Serves published content to the public site and exposes authenticated CRUD to the admin app. See the architecture plan for full context on the design decisions behind this.

## Stack

Java 17, Spring Boot 3.3, Spring Data JPA, PostgreSQL, Flyway, springdoc-openapi.

## Local setup

1. Create a `.env` from `.env.example` (or export the same variables in your shell) — at minimum `DATABASE_PASSWORD` for the `portfolio_app` role.
2. Make sure a local PostgreSQL has a `portfolio` database owned by a `portfolio_app` role.
3. Run:
   ```bash
   ./mvnw spring-boot:run
   ```
   Flyway runs `V1__initial_schema.sql` and `V2__seed_portfolio_content.sql` automatically on startup.
4. API docs: `http://localhost:8080/swagger-ui.html`

## Project layout

```
controller/   REST endpoints — request/response DTOs only
service/      business logic, status transitions, ordering
repository/   Spring Data JPA interfaces
entity/       JPA entities (never returned from controllers)
dto/          request/response DTOs
mapper/       entity <-> DTO (MapStruct)
security/     JWT filter, SecurityConfig
exception/    typed exceptions + @ControllerAdvice
config/       CORS, OpenAPI, storage client
```

## Migrations

Flyway migrations live in `src/main/resources/db/migration`. Never edit a migration that has already run against any shared database — add a new `V{n}__description.sql` instead.
