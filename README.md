# Autoservice REST API (Lab 4)

Spring Boot REST API for managing clients, cars, mechanics, repair orders, and jobs. Business rules remain in the domain and service layers; controllers handle HTTP, DTOs, and response mapping. PostgreSQL stores data through Spring Data JPA, and Flyway manages the schema.

## Requirements and startup

- Java 25
- Maven 3.9+
- Docker Desktop for PostgreSQL and integration tests

Start PostgreSQL 18 with `docker compose up -d`, then run the application with `mvn spring-boot:run`. The database is available at `localhost:5432` with database, username, and password `autoservice`. Run tests with `mvn test`; integration tests use Testcontainers and require Docker.

The application keeps `spring.jpa.open-in-view` disabled. Service reads fetch required relations, and response DTOs are built from fetched data. There is no console demo runner.

## API

All endpoints are under `/api`. Request and response bodies use DTOs; JPA entities are not exposed.

| Method and path | Description |
|---|---|
| `POST /clients`, `GET /clients/{id}` | Register and retrieve a regular or corporate client |
| `POST /cars`, `GET /cars/{id}` | Register a car for an existing client and retrieve it |
| `POST /mechanics`, `GET /mechanics/{id}` | Register and retrieve a mechanic |
| `POST /orders`, `GET /orders/{id}`, `GET /orders?status=...` | Create, retrieve, and optionally filter orders |
| `POST /orders/{id}/jobs` | Add one job |
| `POST /orders/{id}/jobs/batch` | Add a batch of jobs atomically |
| `POST /orders/{id}/jobs/{jobId}/complete` | Complete a job |
| `POST /orders/{id}/diagnose`, `/approve`, `/assign-mechanic`, `/start`, `/complete`, `/cancel` | Perform the corresponding domain transition |

Creation endpoints return `201 Created`; lifecycle and job-completion actions return `200 OK`. `/complete` calculates and stores the final price. There are no status `PUT` or `PATCH` endpoints. Order statuses are `CREATED`, `DIAGNOSTICS`, `APPROVED`, `IN_PROGRESS`, `COMPLETED`, and `CANCELLED`; mechanic specializations are `ENGINE`, `SUSPENSION`, `ELECTRICS`, and `BODYWORK`.

Validation errors and other API failures use RFC 9457 `ProblemDetail` responses. Invalid input returns `400 Bad Request`, missing resources return `404 Not Found`, and business-rule or uniqueness conflicts return `409 Conflict`. **409 is used instead of 422** because these requests are syntactically valid but conflict with the current state of a resource—for example, an invalid order transition, a busy mechanic, or an already-registered VIN. Validation errors include an `errors` array with `field` and `message`.

## Try the API

Open the files in `http/` in IntelliJ IDEA, select the `dev` environment, and run `01-registration.http`, `02-order-lifecycle.http`, then `03-negative.http` in order. The requests pass created IDs between calls and cover registration, the successful order lifecycle and price calculation, plus empty-order approval, starting without a mechanic, a busy mechanic, modifying a completed order, a forbidden transition, duplicate VIN, and request validation.

## Testing

Tests are split into three tag-selected levels:

- **Unit** tests exercise domain rules, pricing, DTO validation, mapping, exception mapping, and Mockito-based services without a database: `mvn test -Dgroups=unit`.
- **Integration** tests exercise services and MockMvc against PostgreSQL 18 in Testcontainers, applying the same Flyway migrations as the application: `mvn test -Dgroups=integration`. Docker must be running. Integration tests clean tables in foreign-key-safe order before each test.
- **E2E** tests start the real HTTP server and use RestAssured against PostgreSQL 18 in Testcontainers: `mvn test -Dgroups=e2e`. Docker must be running. E2E tests use UUID-backed VINs so test data is unique.

An E2E test's `@Transactional` transaction would not roll back server-side changes: the HTTP request is handled on a server thread using its own transaction/connection, while the test transaction is bound to the test thread.

## Design notes

- Domain constructors and transitions enforce business invariants; services coordinate persistence and transactions.
- `addJobs` is transactional so an invalid batch does not partially persist.
- `completeOrder` calculates the final price, validates completion, and persists the status and completion time in one transaction.
- Flyway creates the schema; Hibernate validates it with `ddl-auto: validate`.
