# Copilot Instructions

## Project and build

- Java 17, Spring Boot 4.2.1, Maven, PostgreSQL 17, and Flyway.
- Use the Maven Wrapper instead of a system Maven installation:
  - Windows: `.\mvnw.cmd`
  - macOS/Linux: `./mvnw`
- Start PostgreSQL: `docker compose up -d devsnap-db`. The compose service publishes PostgreSQL on `5432`.
- Run the application: `.\mvnw.cmd spring-boot:run` (after the database is available).
- Build/package: `.\mvnw.cmd clean package`.
- Run the complete test suite: `.\mvnw.cmd test`.
- Run one test class: `.\mvnw.cmd -Dtest=SecurityConfigTest test`.
- Run one test method: `.\mvnw.cmd -Dtest=SecurityConfigTest#healthIsAccessibleWithoutAuthentication test`.
- Build the container: `docker build -t devsnap-backend .`. The Docker build runs `mvn clean package -DskipTests`.
- No separate lint or formatter plugin is configured in `pom.xml`.

`application.properties` imports the optional `.env` file through `spring.config.import=optional:file:.env[.properties]`. The runtime and Spring tests expect these values:

- `POSTGRES_URL`
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `POSTGRES_DB`
- `JWT_SECRET`
- `JWT_ACCESS_TOKEN_EXPIRATION`
- `JWT_REFRESH_TOKEN_EXPIRATION`

Keep `.env` out of commits.

## High-level architecture

- `DevsnapBackendApplication` is the Spring Boot entry point and component-scanning root.
- SpringDoc OpenAPI, Actuator, and Swagger UI are dependencies; no custom OpenAPI configuration has been added.

Consult the relevant guide when working in that area:

- [Controllers, DTOs, use cases, and errors](agent-guides/application.md)
- [Entities, repositories, and migrations](agent-guides/persistence.md)
- [Authentication and security](agent-guides/security.md)
- [Tests](agent-guides/testing.md)
