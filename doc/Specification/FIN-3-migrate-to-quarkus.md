# FIN-3 Implementation Plan: Migrate Backend to Quarkus

## Source

- Jira issue: [FIN-3 - Migrate to Quarkus](https://sebastian-auth.atlassian.net/browse/FIN-3)
- Parent: FIN-2 - Finance App MVP
- Project: FinanceApp
- Priority: Medium
- Status: In Progress

## Requirement

As an IT Architect, migrate the Finance App backend from Spring Boot to Quarkus so the application is suitable for later Kubernetes deployment.

FIN-3 requires:

- The backend to be fully migrated from Spring Boot to Quarkus.
- The backend to use Quarkus instead of Spring Boot.
- PostgreSQL to remain configured.
- README and documentation to be updated.
- IT architecture to be documented in Markdown.

## Acceptance Criteria

- [ ] The application backend no longer uses Spring Boot.
- [ ] The application backend uses Quarkus.
- [ ] PostgreSQL is configured for runtime and test/development use.
- [ ] README and documentation describe Quarkus build/run/test/configuration and architecture.
- [ ] Existing wealth API behavior and financial data remain compatible.

## Current State

The repository is currently a Maven Spring Boot 3.5.6 backend using Java 21. The backend has:

- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`
- `spring-boot-starter-actuator`
- Flyway
- PostgreSQL
- A JPA `WealthEntry` entity
- `WealthEntryRepository`
- `WealthService`
- `GET /api/wealth`
- Angular frontend development integration on port 4200 proxying `/api` to port 8080

The source uses Spring packages and annotations in:

- `FinanceApplication`
- `WealthController`
- `WealthEntry`
- `WealthEntryRepository`
- `WealthService`

## Target State

Use a Maven-based Quarkus 3 application with Java 21 and the Quarkus BOM. The target backend should retain the existing HTTP contract and PostgreSQL schema while replacing Spring-specific application bootstrap, REST, persistence, validation, health, configuration, and test conventions.

Recommended target stack:

- Quarkus REST (formerly RESTEasy Reactive) for `GET /api/wealth`
- Hibernate ORM with Jakarta Persistence
- Optional Quarkus Hibernate ORM with Panache, if adopted consistently
- Flyway for existing versioned migrations
- PostgreSQL JDBC and Agroal
- Quarkus SmallRye Health for `/q/health`
- Quarkus REST/Jackson for JSON
- Bean Validation
- Quarkus test support and REST Assured

The selected Quarkus version and extensions must be pinned and documented. Native compilation is not required for FIN-3 unless separately committed to as a Kubernetes/deployment criterion.

## Migration Design

### 1. Maven and application bootstrap

- Replace the Spring Boot parent and Spring dependencies with a Quarkus Maven plugin/BOM and explicit Quarkus extensions.
- Replace `spring-boot-maven-plugin` with `io.quarkus.platform:quarkus-maven-plugin`.
- Remove Spring Boot test and H2 Spring dependencies unless a separately required compatibility test module needs them.
- Replace `FinanceApplication` Spring bootstrap with standard Quarkus application bootstrap; a `main` method is not required.
- Confirm Java 21 compatibility and remove Spring-specific runtime configuration.

### 2. Configuration

Replace `src/main/resources/application.yml` with Quarkus configuration, preserving environment override names where practical:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Quarkus datasource mapping should use environment properties and include:

- JDBC URL
- username
- password
- Agroal pool settings if needed

Map Flyway:

- Enable migrations.
- Retain `classpath:db/migration`.
- Preserve `V1__`, `V2__`, and `V3__` migrations.
- Confirm migrations are applied for the intended runtime profile.
- Do not recreate or alter existing migrations unless a new corrective migration is required.

Do not use Hibernate schema generation to create or modify the wealth table. Keep an explicit validate/check strategy if supported and appropriate for Quarkus/Hibernate.

### 3. REST API

Port `WealthController` to Quarkus/Jakarta REST:

- Preserve `GET /api/wealth`.
- Preserve the JSON response shape:

```json
[
  {
    "date": "2023-08-01",
    "amount": "5269.00",
    "currency": "EUR"
  }
]
```

- Preserve ISO-8601 dates, explicit decimal string representation, currency, and chronological ordering.
- Preserve empty-list behavior.
- Replace Spring `MediaType`/`RestController` conventions with Jakarta REST and Quarkus JSON configuration.
- Confirm decimal and date serialization remain compatible; avoid binary floating-point values.
- Preserve or explicitly document error behavior.

If Quarkus dev mode is on a port other than 8080, update the Angular proxy configuration consistently. Quarkus default 8080 can remain to avoid frontend changes.

### 4. Persistence

Port the wealth persistence layer to Quarkus Hibernate ORM/Jakarta Persistence:

- Update repository access to Hibernate ORM/Jakarta Persistence or Panache.
- Preserve entity/table mapping for `wealth_entries`.
- Preserve `LocalDate`, `BigDecimal`, `Instant`, UUID, currency, source, and timestamp behavior.
- Preserve chronological repository/service behavior.
- Preserve `ddl-auto`-equivalent validation expectations without allowing Quarkus to generate or mutate the schema.
- Keep database constraints and Flyway migrations authoritative.

Port only necessary Spring-specific annotations/components. Avoid retaining Spring compatibility dependencies as the primary migration route.

### 5. Dependency injection and application structure

Replace Spring stereotypes and constructor injection with CDI:

- REST resource: CDI injection.
- Service: CDI bean.
- Repository: Jakarta Persistence/Hibernate ORM or Panache repository.
- Replace Spring component scanning assumptions with Quarkus/CDI discovery.
- Keep domain and persistence concerns separated from HTTP concerns.

### 6. Tests

Port or replace Spring tests using Quarkus test infrastructure.

Minimum coverage:

- Quarkus application startup.
- `GET /api/wealth` status and response contract.
- Empty repository result.
- Chronological wealth retrieval.
- DTO/entity mapping.
- Decimal and date JSON representation.
- Flyway migration startup against PostgreSQL or Quarkus Dev Services.
- PostgreSQL constraints already covered by repository-specific tests remain valid or are ported where applicable.

Recommended test profiles:

- Unit tests with appropriate Quarkus test support.
- `@QuarkusTest` HTTP tests with REST Assured.
- PostgreSQL-backed tests using a disposable PostgreSQL/Dev Services configuration rather than relying on H2 to validate PostgreSQL-specific behavior.
- Existing Angular unit and Playwright tests should continue to run unchanged unless API/port behavior requires a narrow update.

Tests that depend on Spring MVC, Spring Boot test slices, H2-only Spring configuration, or Spring JPA should be migrated or removed only when an equivalent Quarkus test exists.

### 7. PostgreSQL and Kubernetes-readiness

- Verify runtime datasource configuration through environment variables.
- Verify Flyway runs and existing migrations produce the same schema.
- Verify Quarkus health and readiness endpoints.
- Document PostgreSQL and migration prerequisites for local/container/Kubernetes use.
- Do not add Kubernetes manifests unless requested by FIN-3 or a later story.
- Native executable configuration is optional and should not be accepted as required by this story unless separately specified.

### 8. README and architecture documentation

- Update [README.md](../../README.md) from Spring Boot/Maven to Quarkus/Maven commands and configuration.
- Document local run, test, dev-mode, PostgreSQL, Flyway, Angular proxy, health, and packaging commands.
- Remove or replace Spring-specific statements and defaults.
- Document the selected Quarkus version and extensions.
- Add an IT architecture Markdown document, for example [IT-Architecture.md](../IT-Architecture.md), covering:
  - system context
  - runtime components
  - Angular-to-Quarkus API flow
  - PostgreSQL and Flyway
  - Quarkus CDI/REST/Hibernate boundaries
  - configuration and environment variables
  - health/readiness
  - Kubernetes-oriented deployment considerations
  - migration consequences and future considerations

## Implementation Tasks

### A. Baseline and dependency migration

- [x] A1. Record current test/build baseline and API contract.
- [x] A2. Confirm a supported Quarkus 3.x release compatible with Java 21.
- [x] A3. Replace Spring Boot parent/plugin/dependencies with the Quarkus BOM, plugin, and required extensions.
- [x] A4. Remove Spring Boot/Hibernate/Spring test dependencies that are not required.
- [x] A5. Establish a Quarkus application that builds and starts.
- [x] A6. Remove or replace `FinanceApplication` Spring bootstrap.

### B. Configuration and database

- [x] B1. Convert `application.yml` to Quarkus configuration.
- [x] B2. Preserve `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment overrides.
- [x] B3. Configure PostgreSQL datasource and Agroal.
- [x] B4. Configure Flyway against `classpath:db/migration`.
- [x] B5. Verify V1/V2/V3 against PostgreSQL; the configured local `finance_app` database validated migrations 1-3 and has version 3 applied.
- [x] B6. Verify existing schema and legacy 65-row wealth seed.
- [x] B7. Configure health/readiness behavior and verify endpoints.

### C. Backend code migration

- [x] C1. Port `WealthController` to Jakarta REST/Quarkus REST.
- [x] C2. Port `WealthService` to CDI.
- [x] C3. Port `WealthEntry` persistence mapping.
- [x] C4. Port `WealthEntryRepository` to Hibernate ORM/Jakarta Persistence or Panache.
- [x] C5. Preserve chronological retrieval and empty-list behavior.
- [x] C6. Preserve `GET /api/wealth` JSON and decimal/date behavior.
- [x] C7. Implement a Quarkus/Jakarta REST exception mapper for wealth-data state failures.

### D. Tests

- [x] D1. Replace Spring test slices with Quarkus test equivalents.
- [x] D2. Test Quarkus startup.
- [x] D3. Test `GET /api/wealth`.
- [x] D4. Test chronological repository/service behavior.
- [x] D5. Test empty and error behavior.
- [x] D6. Test PostgreSQL migrations and constraints with PostgreSQL-backed tests.
- [x] D7. Run backend tests.
- [x] D8. Run Angular unit tests and build.
- [x] D9. Run existing UI test(s) with the Quarkus backend.

### E. Documentation and verification

- [x] E1. Update README for Quarkus build/run/test/configuration.
- [x] E2. Add/update IT architecture Markdown.
- [x] E3. Document PostgreSQL/Flyway/Kubernetes prerequisites.
- [x] E4. Remove Spring-specific setup from directly related documentation.
- [x] E5. Verify no Spring Boot application/runtime dependencies remain.
- [x] E6. Verify frontend/API integration.
- [x] E7. Run all relevant backend, frontend, and UI validation.

## Acceptance Mapping

| FIN-3 criterion | Implementation and verification |
|---|---|
| Backend fully migrated | Spring dependencies, bootstrapping, MVC/JPA/test patterns removed or replaced; Quarkus build/start succeeds |
| Backend uses Quarkus | Quarkus BOM/plugin/extensions/CDI/REST/Hibernate/Flyway are active |
| PostgreSQL configured | Quarkus datasource, Flyway, and environment configuration verified against PostgreSQL |
| README/docs updated | README and IT architecture document describe the target stack and operations |
| Existing wealth behavior retained | API, persistence, migrations, JSON, frontend, and tests pass |

## Verification Commands

Exact commands should be confirmed against the selected Maven/Quarkus setup, but the plan targets:

```powershell
./mvnw quarkus:dev
./mvnw test
./mvnw package
```

or, if Maven remains the primary wrapper:

```powershell
mvn quarkus:dev
mvn test
mvn package
```

Frontend:

```powershell
cd frontend
npm test -- --watch=false
npm run build
npm run test:e2e
```

Database and application verification should include Flyway startup logs, the wealth row count, the `wealth_entries` schema, and the `/api/wealth` response.

## Assumptions and Open Decisions

- FIN-3 migration scope is the backend only. The Angular frontend is retained and its API contract is preserved.
- Native compilation is not assumed; Kubernetes suitability should be assessed through container/deployment packaging and not claimed solely from Quarkus JVM mode.
- A supported Quarkus 3.x version must be selected and pinned; no specific patch version is mandated in Jira.
- Hibernate ORM with Panache is acceptable, but the plan does not require Panache if Jakarta Persistence/Hibernate ORM patterns are simpler and preserve behavior.
- PostgreSQL remains the runtime database.
- Flyway migrations are immutable applied history; a new migration should be used for schema corrections rather than editing applied migrations.
- Existing H2 tests may be retained for non-database-specific unit behavior, but PostgreSQL-specific behavior should be validated against PostgreSQL.
- The Angular port/proxy can remain on 8080 if Quarkus is configured for it.
- Jira says "Sprint Boot" in one acceptance-criterion sentence; this is interpreted as "Spring Boot".

