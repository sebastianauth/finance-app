# Finance App Instructions

## Purpose

This application is a personal or organizational finance management system. Its primary purpose is to:

- Track finance transactions and their classifications.
- Manage mortgage accounts, payments, balances, schedules, and amortization.
- Manage treasury activities, including cash position, account balances, reserves, liquidity, and treasury instruments.

Treat financial data as sensitive and correctness-critical. Prefer explicit domain behavior, auditable calculations, and safe defaults over convenience.

## Core domain

The application should support the following concepts, adapting names and boundaries to the implemented stack:

- Transactions: date, amount, currency, description, account, category, counterparty or merchant, and optional reference data.
- Accounts: account identity, account type, currency, opening balance, and current or calculated balance.
- Categories and tags: categorization of transactions for reporting and budgeting.
- Mortgage: principal, interest rate, term, payment schedule, extra payments, balance, and amortization.
- Treasury: cash and account balances, reserves, liquidity views, instruments or investments if implemented, and treasury movements.
- Reconciliation: matching records and identifying differences between internal records and external statements.
- Reporting: summaries and histories for transactions, accounts, mortgage status, and treasury positions.

Do not assume missing financial rules or silently invent accounting behavior. Surface ambiguities and preserve existing calculations unless the request explicitly changes them.

## General engineering guidance

- Follow existing project structure, framework conventions, and build/test workflows.
- Keep domain rules separate from controllers, UI components, and persistence details.
- Use the repository's established API, validation, error-handling, authentication, authorization, and logging patterns.
- Make cross-layer API and schema changes deliberately and consistently.
- Use the smallest coherent change that fully satisfies the request.
- Preserve existing behavior unless the requested change intentionally alters it.
- Update directly related tests and documentation.
- Do not make unrelated cleanup or refactoring changes.

## Financial correctness

- Use the project's established decimal/currency representation; never use binary floating-point types for monetary calculations unless a project-specific constraint requires it and rounding behavior is explicitly controlled.
- Store, calculate, and display currencies explicitly. Do not assume a default currency in calculations.
- Define rounding, precision, and date/time behavior for each financial operation and document it near the implementation.
- Preserve cents and avoid intermediate rounding that can change totals.
- Separate transaction entry from derived balances and schedules.
- Ensure mortgage amortization and extra-payment behavior are based on an explicitly defined calculation model.
- For treasury reports, distinguish actual, available, and projected balances unless the domain model says they are equivalent.
- Use UTC or an explicitly documented timezone policy for stored timestamps and date-only financial periods.
- Review balances and reports for signed amounts, reversals, refunds, transfers, and voided transactions.

## Security and privacy

- Treat account numbers, credentials, identity data, transaction descriptions, statements, and other financial records as sensitive.
- Never log secrets, access tokens, full account identifiers, or unnecessary personal/financial details.
- Use least-privilege authorization for all financial data and operations.
- Validate ownership, tenant, and account scope on the backend; do not rely on UI restrictions.
- Use project-standard authentication and secret/configuration management.
- Consider audit trails for important financial changes, imports, and adjustments.
- Never place secrets or credentials in source files or migration scripts.

## Data and persistence

- Use migrations for schema changes and follow the project's migration tooling.
- Model constraints, uniqueness, referential integrity, nullability, and currency explicitly.
- Consider PostgreSQL types, indexes, transactions, and query plans for frequent reporting and reconciliation workloads.
- Keep import and reconciliation operations idempotent where external records may be replayed.
- Avoid exposing persistence entities directly in public APIs when DTO/domain boundaries provide safer contracts.
- Preserve auditability and avoid physically deleting records when the domain requires reversals or history.

## API and UI

- Define clear request/response types, validation, status codes, pagination, filtering, and error responses.
- Use consistent formatting and currencies in UI displays, but keep calculation and stored values precise.
- Show clear confirmation and consequences for balance-affecting, mortgage-changing, or treasury-changing actions.
- Handle loading, empty, error, and partial/reconciliation states explicitly.
- Make financial workflows accessible and avoid relying on color alone to communicate status.

## Testing

- Add focused tests for financial calculations, rounding, currency handling, edge cases, and regressions.
- Test signed amounts, reversals, transfers, refunds, voided records, and reconciliation mismatches when applicable.
- Test mortgage schedules and extra payments against a documented example or fixture.
- Test treasury totals and report scopes to prevent cross-account or currency aggregation errors.
- Test authorization and ownership boundaries for sensitive endpoints.
- Run the narrowest relevant backend/frontend/database tests, then broader affected suites when feasible.
- Report test/build commands and outcomes; call out unavailable validation or environment prerequisites.
