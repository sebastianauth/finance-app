# FIN-1 Implementation Plan: Wealth Overview

## Source

- Jira issue: [FIN-1 - Wealth Overview](https://sebastian-auth.atlassian.net/browse/FIN-1)
- Project: FinanceApp
- Priority: Medium
- Attached data: [wealth.csv](./wealth.csv)

## Requirement

As a Finance Manager, I want to view a visual overview of my wealth so that I can manage my financials.

FIN-1 requires:

- A table containing the wealth data date and amount.
- A line chart with date on the x-axis and amount on the y-axis.
- A trend line on the chart.
- Unit tests.
- A UI test.

Acceptance criteria:

- [ ] Wealth data table has been created.
- [ ] Wealth is visualized in a line chart.

## Attached data

`wealth.csv` uses:

- Semicolon (`;`) separators.
- `dd.MM.yyyy` dates.
- European number formatting, for example `5.269,00 €`.
- EUR values.

The CSV is legacy source data for a one-time migration. It is to be stored in PostgreSQL and must not remain only in a classpath resource or browser-readable static asset.

There is no application import/upload function required in FIN-1. Legacy migration activities may transform the CSV and load the resulting rows, but the running application will only read the migrated PostgreSQL data.

## Persistence design

Add a Flyway migration for a `wealth_entries` table:

```sql
CREATE TABLE wealth_entries (
    id UUID PRIMARY KEY,
    observed_on DATE NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency CHAR(3) NOT NULL,
    source VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_wealth_entries_observed_currency UNIQUE (observed_on, currency),
    CONSTRAINT ck_wealth_entries_currency CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX idx_wealth_entries_observed_on
    ON wealth_entries (observed_on);
```

Rationale:

- `observed_on` is a date-only snapshot date.
- `amount` uses PostgreSQL `NUMERIC(19, 4)` instead of floating-point types.
- `currency` makes future multi-currency support explicit.
- The unique constraint prevents duplicate snapshots for the same date and currency.
- `source` identifies the legacy source or document.

Do not add `wealth_entries` to JPA with `ddl-auto=create/update`; create it through the next Flyway versioned migration and keep Hibernate validation enabled.

The legacy rows should be introduced through an appropriate one-time migration mechanism (for example, a reviewed seed migration or a controlled legacy migration runbook). Application code should not perform CSV import at runtime.

## Small implementation tasks

### A. Database migration and schema

- [x] A1. Confirm the next Flyway version and naming convention.
- [x] A2. Create a new versioned migration, for example `V2__create_wealth_entries.sql`.
- [x] A3. Add the `wealth_entries` table with UUID primary key.
- [x] A4. Add `observed_on`, `amount`, `currency`, `source`, and timestamp columns.
- [x] A5. Add the currency format check constraint.
- [x] A6. Add the unique `(observed_on, currency)` constraint.
- [x] A7. Add an index on `observed_on`.
- [x] A8. Run the migration against a PostgreSQL test/database instance.
- [x] A9. Verify Flyway history and resulting table/constraints using SQL or a PostgreSQL integration test.

### B. Legacy CSV migration

- [x] B1. Keep `wealth.csv` as legacy migration source evidence, not as an application runtime resource.
- [x] B2. Document CSV format: semicolon separator, `dd.MM.yyyy` date, decimal comma, thousands dot, and EUR.
- [x] B3. Convert/normalize legacy dates to PostgreSQL `DATE` values as part of the migration.
- [x] B4. Convert/normalize legacy amounts to PostgreSQL `NUMERIC(19, 4)` values as part of the migration.
- [x] B5. Remove currency symbols and grouping separators during legacy conversion.
- [x] B6. Reject or review blank, malformed, or duplicate dates/currencies during migration preparation.
- [x] B7. Store a source identifier in the `source` column, for example `JIRA-FIN-1/wealth.csv`.
- [x] B8. Add a one-time Flyway seed migration or runbook for loading the converted legacy rows.
- [x] B9. Make the one-time legacy migration explicit and deterministic; do not add a reusable application import endpoint or startup import.
- [x] B10. Verify the loaded row count matches the 65 data rows in `wealth.csv`.
- [x] B11. Verify source dates and EUR amounts after migration.
- [x] B12. Verify rerunning a migration against an already migrated database does not duplicate data.

### C. Backend domain and persistence

- [x] C1. Define a `WealthEntry` JPA entity matching `wealth_entries`.
- [x] C2. Define a `WealthEntryRepository` with an ordered date query.
- [x] C3. Define a wealth read DTO; do not expose JPA entities directly.
- [x] C4. Define a wealth application/service component.
- [x] C5. Implement chronological retrieval from PostgreSQL.
- [x] C6. Map persistence values to read DTO values.
- [x] C7. Return ISO-8601 dates and a stable decimal string representation in JSON.
- [x] C8. Define/read empty repository results as an empty list.
- [x] C9. Surface database failures and reject invalid required repository values.

### D. Backend API

- [x] D1. Implement `GET /api/wealth`.
- [x] D2. Validate the endpoint's request and response contract.
- [x] D3. Document that this initial dataset is unpaginated.
- [x] D4. Implement repository-standard error handling through Spring defaults; add application-specific handling if the API needs domain-specific errors.
- [ ] D5. Configure CORS only if Angular runs on a separate origin (pending frontend deployment decision).
- [x] D6. Return EUR with each record.

### E. Backend tests

- [x] E1. Test repository mapping for legacy-migrated values.
- [x] E2. Test source identifier handling.
- [x] E3. Test duplicate-date repository constraints (PostgreSQL test passed).
- [x] E4. Test that invalid/unsupported currency values are rejected (PostgreSQL test passed).
- [x] E5. Test legacy data migration verification/query behavior (PostgreSQL test passed).
- [ ] E6. Add a PostgreSQL-backed repository/integration test for ordered retrieval.
- [x] E7. Add a Spring slice test for `GET /api/wealth`.
- [x] E8. Test empty-result behavior.
- [x] E9. Test API mapping for migrated `NUMERIC` and `DATE` values.

### F. Angular setup

- [x] F1. Confirm the Angular version to use (Angular 22).
- [x] F2. Add Angular project scaffolding under `frontend/`.
- [x] F3. Configure API base URL/environment settings (development uses `/api` with proxy).
- [x] F4. Decide whether Angular is deployed separately or built into Spring static resources (separate development app, deployment integration deferred).
- [x] F5. Configure Spring/Angular development integration (Angular proxy to Spring port 8080).
- [x] F6. Select chart approach (native responsive SVG; no chart dependency).

### G. Wealth overview frontend

- [x] G1. Add typed wealth API models.
- [x] G2. Add a wealth API service.
- [x] G3. Add a `wealth-overview` feature/component (root app implements the overview).
- [x] G4. Render date and amount columns in an accessible table.
- [x] G5. Format dates for German locale.
- [x] G6. Format EUR amounts for German locale.
- [x] G7. Add loading state.
- [x] G8. Add empty state.
- [x] G9. Add error/unavailable-data state.
- [x] G10. Convert API records to chronological chart points.
- [x] G11. Render a line chart with date on the x-axis.
- [x] G12. Render amount on the y-axis.
- [x] G13. Calculate a linear-regression trend line.
- [x] G14. Render the trend line as a separate SVG dataset.
- [x] G15. Add a chart description or text alternative.
- [x] G16. Make chart/table layout responsive.

### H. Frontend unit tests

- [x] H1. Test API response mapping.
- [x] H2. Test date presentation.
- [x] H3. Test EUR amount presentation.
- [x] H4. Test chronological chart-point generation.
- [x] H5. Test linear-regression trend calculation.
- [x] H6. Test loading state.
- [x] H7. Test empty state.
- [x] H8. Test error state.

### I. UI test

- [x] I1. Select the smallest project-supported browser-test tool.
- [x] I2. Configure the UI-test project/environment.
- [x] I3. Test opening the wealth overview.
- [x] I4. Test presence of date and amount table columns.
- [x] I5. Test table data rendering.
- [x] I6. Test line chart rendering.
- [x] I7. Test trend-line rendering.
- [x] I8. Test loading and error UI when practical.

### J. Integration and documentation

- [x] J1. Document PostgreSQL setup for the wealth migration.
- [x] J2. Document the one-time legacy CSV migration and repeatability safeguards.
- [x] J3. Document backend and frontend run commands.
- [x] J4. Run Maven tests.
- [x] J5. Run PostgreSQL migration validation.
- [x] J6. Run Angular unit tests.
- [x] J7. Run Angular build.
- [x] J8. Run the UI test.
- [x] J9. Confirm all FIN-1 acceptance criteria.

## API shape

The initial read-only response can use:

```json
[
  {
    "date": "2023-08-01",
    "amount": "5269.00",
    "currency": "EUR"
  }
]
```

The exact JSON number/string representation should follow the project API convention. Because the data is financial, prefer an explicit decimal string or configured JSON decimal serialization and avoid binary floating-point types.

The `/api/wealth` response serializes `amount` as a decimal string (for example `"5269.00"`), `date` as ISO-8601, and `currency` per record. The initial result is unpaginated.

## Legacy CSV migration

The initial CSV contains 65 data rows (66 lines including the header). The legacy migration should:

- Transform all supplied rows for PostgreSQL.
- Store values in `wealth_entries`.
- Preserve the source date and EUR amount.
- Be one-time and deterministic.
- Produce no duplicate records.
- Use a documented source identifier.
- Be validated against the source count and values.

No application import, upload, scheduled import, or startup import is required. The CSV is legacy source evidence and migration input, not a runtime application feature.

## Acceptance mapping

| Acceptance criterion | Implementation and verification |
|---|---|
| Wealth data table has been created | PostgreSQL `wealth_entries` table plus Angular table bound to `/api/wealth`; unit/UI tests |
| Wealth is visualized in a line chart | Angular chart with date/amount datasets and trend line; UI test |

## Assumptions and open decisions

- FIN-1 is read-only; no wealth editing, upload, or application import behavior is specified.
- The attached CSV is initial legacy source data and should be loaded into PostgreSQL as part of a one-time legacy migration.
- No runtime CSV parsing or import function should be implemented.
- The intended trend-line algorithm is linear regression unless Jira or product requirements specify otherwise.
- Angular is not yet present in the repository.
- The chart/trend-line dependency must match the selected Angular version.
- EUR is the source currency.
- Confirm whether duplicate observations for a date should be rejected or allowed for another account/portfolio scope.

## Suggested implementation order

1. Database migration.
2. Legacy CSV conversion/migration design.
3. One-time deterministic legacy data migration.
4. JPA repository and wealth API.
5. Backend tests.
6. Angular setup.
7. Table and chart.
8. Trend line.
9. Frontend/UI tests.
10. Integration and documentation.
