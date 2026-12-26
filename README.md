# Finance App

Spring Boot/Maven backend for tracking transactions and managing mortgage and treasury data.

## Requirements

- Java 21
- Maven 3.9+
- PostgreSQL  (for local/runtime use)

## Configuration

The application uses PostgreSQL by default:

| Property | Environment variable | Default |
|---|---|---|
| Datasource URL | `DB_URL` | `jdbc:postgresql://localhost:5432/finance_app` |
| Username | `DB_USERNAME` | `finance_app` |
| Password | `DB_PASSWORD` | empty |

Create a PostgreSQL database and role, then set `DB_PASSWORD` (and overrides if needed).

## Run

```powershell
mvn spring-boot:run
```

The application exposes Actuator health and info endpoints under `/actuator`.

## Wealth overview

Run the Angular frontend separately:

```powershell
cd frontend
npm start
```

The wealth overview is available at [http://localhost:4200](http://localhost:4200). The Angular development server proxies `/api/wealth` to the Spring Boot backend at `http://localhost:8080`.

### PostgreSQL setup

Create the application database and role (adjust names and passwords for your environment), for example:

```sql
CREATE ROLE finance_app LOGIN PASSWORD '<password>';
CREATE DATABASE finance_app OWNER finance_app;
```

Configure the Spring Boot datasource before startup:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/finance_app"
$env:DB_USERNAME = "finance_app"
$env:DB_PASSWORD = "<password>"
mvn spring-boot:run
```

Flyway runs `V1__initial_schema.sql`, `V2__create_wealth_entries.sql`, and `V3__seed_wealth_entries_from_legacy_csv.sql` automatically. `wealth_entries` is validated by Hibernate (`ddl-auto=validate`) and should not be created or changed through Hibernate schema generation.

### Legacy CSV migration

`doc/wealth.csv` is legacy migration evidence, not a runtime application resource. It is semicolon-delimited, uses `dd.MM.yyyy` dates and European decimal formatting, and contains 65 EUR data rows. The reviewed `V3__seed_wealth_entries_from_legacy_csv.sql` migration performs the deterministic one-time load; the application does not parse or import CSV files at runtime.

The seed is repeatable at the SQL level: it uses deterministic IDs and `ON CONFLICT (observed_on, currency) DO UPDATE`, so rerunning/reapplying the seed updates the same observations rather than duplicating them. Flyway itself does not rerun an applied migration. Validate a migrated database with:

```sql
SELECT COUNT(*) FROM wealth_entries;
SELECT COUNT(*) FROM wealth_entries WHERE source = 'JIRA-FIN-1/wealth.csv';
```

The expected legacy-source count is 65.

### Run and validate

Backend:

```powershell
mvn spring-boot:run
mvn test
```

Frontend:

```powershell
cd frontend
npm start
npm test -- --watch=false
npm run build
npm run test:e2e
```

Run the PostgreSQL migration validation against a disposable or dedicated database, then optionally run PostgreSQL-specific constraint tests with `DB_PASSWORD` set and the usual `DB_URL`/`DB_USERNAME` overrides.

## Test

Tests use an in-memory H2 database and do not require PostgreSQL:

```powershell
mvn test
```

## Database migrations

Flyway migrations are stored in `src/main/resources/db/migration`.

- Versioned migrations use `V<version>__<description>.sql`.
- Applied migrations must not be edited; add a new migration for schema changes.
- `V1__initial_schema.sql` creates the initial accounts, categories, and transactions tables.
- Runtime migrations run automatically during Spring Boot startup.
- Hibernate is configured with `ddl-auto=validate`, so entities must remain compatible with migrated PostgreSQL schemas.

The migration path can be changed with `spring.flyway.locations` and database settings through `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.
