# Finance App IT Architecture

## System context

Finance App consists of an Angular frontend, a Quarkus Java backend, and PostgreSQL. The frontend
uses the backend's `/api` HTTP contract; PostgreSQL is the authoritative runtime data store.

## Architecture diagram

```mermaid
flowchart LR
    browser[Browser]
    angular[Angular frontend<br/>Development server]
    quarkus[Quarkus JVM application]
    rest[Jakarta REST<br/>WealthController]
    service[CDI WealthService]
    repository[Hibernate ORM / Panache<br/>WealthEntryRepository]
    postgres[(PostgreSQL)]
    flyway[Flyway migrations]
    health[SmallRye Health<br/>/q/health]

    browser -->|HTTP| angular
    angular -->|/api/* proxy| rest
    rest --> service
    service --> repository
    repository -->|JDBC| postgres
    flyway -->|migrations| postgres
    quarkus --- rest
    quarkus --- service
    quarkus --- repository
    quarkus --- flyway
    quarkus --- health
```

## Runtime components

- Angular development server: serves the browser application and proxies `/api` to Quarkus.
- Quarkus JVM application: provides Jakarta REST resources, CDI services, Hibernate ORM/Panache
  persistence, Flyway startup migrations, and SmallRye Health endpoints.
- PostgreSQL: stores application and wealth snapshot data.

## Request flow

Browser or Angular application

1. Angular calls `/api/wealth`.
2. The Angular development server proxies `/api` to `http://localhost:8080`.
3. Quarkus `WealthController` invokes CDI `WealthService`.
4. `WealthService` reads `WealthEntryRepository`.
5. Hibernate ORM/Panache queries PostgreSQL.
6. Quarkus serializes `WealthEntryReadDto` records as JSON.

## Persistence

Flyway owns the schema and runs versioned migrations from `db/migration`. Hibernate ORM uses
validate schema management at runtime and must not generate or mutate the PostgreSQL schema.
The initial wealth data is seeded once by `V3__seed_wealth_entries_from_legacy_csv.sql`.

Financial values use PostgreSQL `NUMERIC(19, 4)` and Java `BigDecimal`. API decimal values are
serialized explicitly rather than through binary floating-point values.

## Configuration

Runtime datasource settings are environment-configurable:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Defaults are suitable for local PostgreSQL development, but production deployments should provide
explicit credentials and connection settings through their secret/configuration mechanism.

## Health

SmallRye Health is installed and exposes Quarkus health endpoints under `/q/health`. Kubernetes
deployments should configure liveness/readiness probes against the deployed application's health
endpoints after deployment-specific security and network rules are defined.

## Kubernetes-readiness

Quarkus separates runtime configuration from application code and the backend can be packaged as
a JVM application, supporting later containerization. Before Kubernetes deployment, a later story
should add:

- a container image strategy,
- Kubernetes manifests or Helm/Kustomize configuration,
- datasource secret/configuration injection,
- health probe configuration,
- resource and scaling settings,
- migration execution policy,
- and environment-specific ingress/network policy.

Native compilation is not a requirement of FIN-3.

## Migration consequences

Spring Boot application/bootstrap, MVC, Spring Data/JPA repository, and Spring test conventions
have been replaced with Quarkus/CDI, Jakarta REST, Hibernate ORM/Panache, and Quarkus test
infrastructure. The HTTP and persisted wealth behavior should remain compatible; migration work
must continue to validate the `/api/wealth` contract and PostgreSQL schema.
