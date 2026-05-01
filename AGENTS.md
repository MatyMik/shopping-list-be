# AGENTS Guide

## Project Snapshot
- Stack: Spring Boot 3.5 (Java 21, Gradle Kotlin DSL) in `build.gradle.kts`.
- App code includes bootstrap plus baseline infra/domain classes under `src/main/java/com/shoppinglist/{config,common,user}`.
- Data model is migration-managed via Flyway SQL in `src/main/resources/db/migration/V1__init.sql` and `V2__create_users_table.sql`.
- Main runtime profile uses PostgreSQL; tests use an in-memory H2 DB with PostgreSQL compatibility mode.

## Architecture and Data Flow (Current State)
- Entry point: `@SpringBootApplication` in `com.shoppinglist` package.
- Persistence-first setup: schema is migration-managed (`spring.jpa.hibernate.ddl-auto=none`, Flyway enabled).
- Migrations currently define:
  - `shopping_lists` (parent list records)
  - `shopping_list_items` (child rows, FK to `shopping_lists(id)`, `ON DELETE CASCADE`)
  - `users` (UUID PK, unique `email`, `password_hash`, audit columns)
- Current runtime components include baseline config (`SecurityConfiguration`, `OpenApiConfiguration`, `JpaAuditingConfiguration`), shared `AuditableEntity`, and `User` + `UserRepository`.

## Developer Workflows
- Run tests:
```bash
./gradlew test
```
- Postgres-backed integration tests are under `src/test/java/com/shoppinglist/integration` and use Testcontainers (`BasePostgresIntegrationTest`), with tests skipped automatically when Docker is unavailable.
- Run app locally:
```bash
./gradlew bootRun
```
- Start local Postgres dependency:
```bash
docker compose up -d
```
- Health/docs endpoints are expected from dependencies once app runs:
  - Actuator (`spring-boot-starter-actuator`)
  - OpenAPI UI (`springdoc-openapi-starter-webmvc-ui`)

## Configuration Conventions
- Application name is set in `src/main/resources/application.properties`.
- Main DB config lives in `src/main/resources/application.yml`.
- Test profile config is isolated in `src/test/resources/application-test.yml` and is used by tests annotated with `@ActiveProfiles("test")` (for example `ShoppingListBackendApplicationTests`, `UserRepositoryTest`, and config tests).
- Test profile disables Flyway (`spring.flyway.enabled: false`) and uses H2 URL:
  - `jdbc:h2:mem:shoppinglist;MODE=PostgreSQL;...`
- Containerized integration tests use `@ActiveProfiles("it")` in `BasePostgresIntegrationTest` and rely on Spring Boot `@ServiceConnection` with a PostgreSQL Testcontainer.

## Integration Points and Dependencies
- Core starters in use: Web, Validation, Data JPA, Security, Actuator.
- DB/migrations: PostgreSQL driver + Flyway core + Flyway PostgreSQL extension.
- API docs: `org.springdoc:springdoc-openapi-starter-webmvc-ui`.
- Containerized dependency: PostgreSQL 16 in `docker-compose.yml`.
- Test integrations: Testcontainers (`junit-jupiter`, `postgresql`) and Spring Boot Testcontainers support.

## Important Repo-Specific Notes
- Local Postgres defaults are aligned on `5432` (`docker-compose.yml` and `application.yml` via `${DB_PORT:5432}`), and can be overridden with `DB_*` environment variables.
- Because `ddl-auto` is `none`, schema changes must be made through new Flyway migrations, not JPA auto-generation.
- AI conventions currently come from this root `AGENTS.md` file (glob search found no additional instruction files such as `.github/copilot-instructions.md`, `CLAUDE.md`, or rule directories).

