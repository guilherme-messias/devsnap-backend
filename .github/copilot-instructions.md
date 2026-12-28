# Copilot Instructions

## Project and build

- This is a Java 17 Spring Boot 4.2.1 REST backend built with Maven. Use the Maven Wrapper rather than a system Maven installation:
  - Windows: `.\mvnw.cmd`
  - macOS/Linux: `./mvnw`
- Start a local PostgreSQL 17 instance with `docker compose up -d devsnap-db`. The database is published on port `5432` and uses the `.env` values for `POSTGRES_USER`, `POSTGRES_PASSWORD`, and `POSTGRES_DB`.
- Run the application with `.\mvnw.cmd spring-boot:run` after the database is available.
- Compile/package with `.\mvnw.cmd clean package`.
- Run the complete test suite with `.\mvnw.cmd test`.
- Run one test class with `.\mvnw.cmd -Dtest=SecurityConfigTest test`.
- Run one test method with `.\mvnw.cmd -Dtest=SecurityConfigTest#healthIsAccessibleWithoutAuthentication test`.
- Build the container with `docker build -t devsnap-backend .`. The container build runs `mvn clean package -DskipTests`.
- No separate lint or formatter plugin is configured in `pom.xml`.

The application context and integration tests require PostgreSQL; start the Compose database before running the full suite. Environment variables are loaded from the optional `.env` file through `spring.config.import=optional:file:.env[.properties]`.

## Architecture

- `DevsnapBackendApplication` is the Spring Boot entry point and is also the root of component scanning.
- Main source follows Spring package organization under `src/main/java/br/com/guilhermemessias/devsnapbackend`.
- Feature code is grouped by domain module, for example `modules/episodes` and `modules/focus_sessions`.
- Persistence is JPA/Hibernate with Spring Data JPA dependencies. Entities currently use UUID primary keys and enum fields stored as strings.
- Schema changes are SQL Flyway migrations in `src/main/resources/db/migration`; follow the existing `V<number>__<description>.sql` naming convention and do not modify migrations that may already have been applied.
- PostgreSQL connection settings come from `POSTGRES_URL`, `POSTGRES_USER`, and `POSTGRES_PASSWORD` in `application.properties`.
- Spring Security is centralized in `SecurityConfig`: `/actuator/health` is public and all other routes require authentication. The health endpoint exposes details only when authorized.
- SpringDoc OpenAPI is a dependency; actuator and OpenAPI UI support are available in the application, but no controllers or custom API configuration have been added beyond the initial entities/security setup.

## Repository conventions

- Keep feature code under `modules/<feature>` and separate enum types in an `enums` package beside the entity, as in `modules/episodes/enums` and `modules/focus_sessions/enums`.
- JPA entity classes use the `*Entity` suffix, `@Entity`, `@Table(name = "...")`, Lombok `@Data` and `@NoArgsConstructor`, `GenerationType.UUID`, and enum values with `@Enumerated(EnumType.STRING)`.
- Database table and migration SQL use snake_case. Match that convention for new columns; this is especially important for fields such as `ai_status`, whose Java field name mirrors the database column.
- Treat `episodes.status` and `focus_sessions.ai_status` as enum-backed values. Update the matching Java enum and Flyway migration together when adding a status.
- Security tests use Spring MVC test infrastructure plus `springSecurity()`, with a nested test configuration importing `SecurityConfig` and a test controller. Place security rules in `SecurityConfig` and test their behavior through `MockMvc`, rather than unit-testing configuration internals.
- JUnit 5 tests live under `src/test/java` in packages matching the main source packages. A Spring context smoke test is in `DevsnapBackendApplicationTests`.
- `.env` and IntelliJ/IDE output directories are ignored; do not commit local credentials or generated `target/` output.
