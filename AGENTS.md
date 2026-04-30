# AGENTS Guide

## Project Snapshot
- Stack: Spring Boot 3.5 (Java 21, Gradle Kotlin DSL) in `build.gradle.kts`.
- Current app code is minimal bootstrap only: `src/main/java/com/shoppinglist/ShoppingListBackendApplication.java`.
- Data model is already defined via Flyway SQL in `src/main/resources/db/migration/V1__init.sql`.
- Main runtime profile uses PostgreSQL; tests use an in-memory H2 DB with PostgreSQL compatibility mode.

## Architecture and Data Flow (Current State)
- Entry point: `@SpringBootApplication` in `com.shoppinglist` package.
- Persistence-first setup: schema is migration-managed (`spring.jpa.hibernate.ddl-auto=none`, Flyway enabled).
- Migration `V1__init.sql` defines:
  - `shopping_lists` (parent list records)
  - `shopping_list_items` (child rows, FK to `shopping_lists(id)`, `ON DELETE CASCADE`)
- No controller/service/repository classes exist yet; treat this as a foundation project where DB schema and infra are prepared first.

## Developer Workflows
- Run tests:
```bash
./gradlew test
```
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
- Test profile config is isolated in `src/test/resources/application-test.yml` and activated by `@ActiveProfiles("test")` in `ShoppingListBackendApplicationTests`.
- Test profile disables Flyway (`spring.flyway.enabled: false`) and uses H2 URL:
  - `jdbc:h2:mem:shoppinglist;MODE=PostgreSQL;...`

## Integration Points and Dependencies
- Core starters in use: Web, Validation, Data JPA, Security, Actuator.
- DB/migrations: PostgreSQL driver + Flyway core + Flyway PostgreSQL extension.
- API docs: `org.springdoc:springdoc-openapi-starter-webmvc-ui`.
- Containerized dependency: PostgreSQL 16 in `docker-compose.yml`.

## Important Repo-Specific Notes
- Port mismatch to verify before local runs:
  - `docker-compose.yml` maps Postgres on `5432`.
  - `application.yml` points to `localhost:5433`.
- Because `ddl-auto` is `none`, schema changes must be made through new Flyway migrations, not JPA auto-generation.
- There are currently no AI instruction files besides this one (no `.github/copilot-instructions.md`, `CLAUDE.md`, or existing `AGENTS.md` were found during glob search).

