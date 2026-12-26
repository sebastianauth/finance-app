# Finance App

Finance App is a Java 21 and Quarkus 3 backend with an Angular frontend for finance and wealth data.

## Requirements

- Java 21
- Maven 3.9+
- PostgreSQL for runtime use
- Node.js and npm for the frontend

## Backend configuration

The runtime datasource uses PostgreSQL:

| Property | Environment variable | Default |
|---|---|---|
| JDBC URL | `DB_URL` | `jdbc:postgresql://localhost:5432/finance_app` |
| Username | `DB_USERNAME` | `finance_app` |
| Password | `DB_PASSWORD` | empty |

Example PostgreSQL setup:

```sql
CREATE ROLE finance_app LOGIN PASSWORD '<password>';
CREATE DATABASE finance_app OWNER finance_app;
```

Configure and run the backend:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/finance_app"
$env:DB_USERNAME = "finance_app"
$env:DB_PASSWORD = "<password>"
mvn quarkus:dev
```

The backend listens on `http://localhost:8080` in Quarkus development mode.

## Build and test

```powershell
mvn test
mvn package
```

Quarkus health endpoints are under `/q/health`. The wealth API is `GET /api/wealth`.

Tests use an in-memory H2 datasource by default. PostgreSQL-specific constraint tests use the
`PostgresTestProfile` and require `DB_PASSWORD` plus the configured `DB_URL`/`DB_USERNAME`
defaults or overrides.

## PostgreSQL and Flyway

Flyway runs migrations from `src/main/resources/db/migration` at startup. Existing migrations are:

- `V1__initial_schema.sql`
- `V2__create_wealth_entries.sql`
- `V3__seed_wealth_entries_from_legacy_csv.sql`

Do not edit applied migrations. Add a new versioned migration for schema changes.
Hibernate ORM schema management is validate-only for runtime configuration.

Validate the migrated database:

```sql
SELECT COUNT(*) FROM wealth_entries;
SELECT COUNT(*) FROM wealth_entries WHERE source = 'JIRA-FIN-1/wealth.csv';
```

The expected legacy-source count is 65.

## Legacy CSV migration

`doc/wealth.csv` is legacy migration evidence, not a runtime application resource. It uses
semicolon delimiters and European date/number formatting. The reviewed `V3__...sql` migration
performs the deterministic one-time load; the application does not parse or import CSV at runtime.

## Frontend

Run the Angular frontend separately:

```powershell
cd frontend
npm start
```

The Angular development server is available at `http://localhost:4200` and proxies `/api` to
the Quarkus backend at `http://localhost:8080`.

Frontend validation:

```powershell
cd frontend
npm test -- --watch=false
npm run build
npm run test:e2e
```

For Playwright UI tests, start the Quarkus backend and let the Playwright configuration start
the Angular development server, or start both explicitly.

## Architecture

See [IT-Architecture.md](doc/IT-Architecture.md) for the runtime, data, configuration,
health, and Kubernetes-readiness architecture.
