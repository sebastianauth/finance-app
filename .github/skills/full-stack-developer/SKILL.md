---
name: full-stack-developer
description: Develop and review full-stack applications with Quarkus, Hibernate ORM, Angular, Apache ECharts, and PostgreSQL. Use for cross-layer feature implementation, integration debugging, chart implementation, schema and API design, and focused end-to-end validation.
---

# Full Stack Developer

Use this skill for full-stack work spanning Angular frontend, Quarkus backend, Hibernate persistence, and PostgreSQL database design.

## Principles

- Follow existing repository architecture and framework versions.
- Trace features across Angular, HTTP/API contracts, Quarkus resources/services, Hibernate mappings, and PostgreSQL.
- Prefer framework-supported patterns and established project conventions over new abstractions.
- Preserve API compatibility and database behavior unless the request explicitly changes it.
- Keep concerns separated: presentation, application, domain, persistence, and database schema.
- Never commit secrets or credentials; use project-standard externalized configuration.
- Make cross-layer changes coherent and validate the narrowest relevant backend and frontend test suites.

## Quarkus

- Follow the project's Quarkus platform/BOM version and add capabilities through Quarkus extensions rather than introducing parallel frameworks.
- Use CDI/ArC for injection and keep resources thin; place business behavior in application-scoped services or domain types.
- Prefer Jakarta REST/Quarkus REST for HTTP resources and Jakarta Validation for request and domain validation.
- Use `application.properties` or `application.yaml` for externalized configuration and typed configuration mappings for related settings.
- Keep build-time versus runtime configuration fixed/overridable appropriately; do not read runtime secrets or environment-specific values at build time.
- Use Quarkus Dev Mode (`quarkus dev`) for live coding and the Dev UI for local extension and application inspection.
- Prefer Dev Services for unconfigured development/test dependencies such as databases and brokers when a container environment is available; explicitly configure production connections and use profiles to keep dev/test and production settings separate.
- Use Quarkus transactions (`@Transactional`) around application use cases and respect `@Transactional`/Hibernate session boundaries.
- Use Quarkus extensions for security, REST clients, observability, OpenAPI, messaging, and other capabilities; preserve the project's authorization and error-response conventions.
- Use `@QuarkusTest` and REST Assured or the project-standard test style for HTTP behavior, and inject tested beans/resources only through supported Quarkus test mechanisms.
- Run application checks in JVM mode and native builds only when the project requires native validation or packaging; account for native closed-world constraints and reflection/resource registration.
- Consult the official [Quarkus guides](https://quarkus.io/guides/) for extension-specific configuration and supported patterns.

## Hibernate ORM

- Use Hibernate ORM with Jakarta Persistence and, when Panache is selected, follow its repository or active-record style consistently; do not mix styles without a clear reason.
- Prefer Panache repository entities and repository beans for domain-heavy code unless the project already establishes the active-record pattern.
- Keep entity mappings, fetch plans, cascades, and identifiers deliberate; avoid public or unbounded fetch behavior.
- Use parameterized HQL/JPQL or repository/Panache queries; never concatenate untrusted SQL.
- Prevent N+1 queries and lazy-loading surprises through appropriate fetch strategies and use-case transaction boundaries.
- Use optimistic or pessimistic locking only when the concurrency requirement calls for it.
- Preserve identifiers, schema compatibility, and the project's migration strategy.
- Keep schema management appropriate to environment; do not use development/test schema behavior as a production migration strategy.
- Add persistence tests for mappings and query behavior when a bug or changed relationship could regress.

## Angular frontend development

- Follow the project's Angular version, standalone/component/module conventions, and standalone style.
- Keep components focused on presentation and user interaction; place reusable business and integration logic in appropriate services.
- Type API models and use the project's HTTP/error-handling patterns.
- Manage async data and subscriptions safely; prefer project conventions such as Signals or RxJS operators consistently.
- Build reactive or template-driven forms using the project's established approach and provide accessible validation feedback.
- Preserve routing, guard, and state conventions.
- Keep templates readable and avoid unnecessary imperative DOM or state work.
- Add focused component/service tests for behavior introduced or fixed.

## Apache ECharts

Use Apache ECharts for complex charts, and use ordinary Angular/CSS UI elements for controls and supporting content. Prefer the project's established Angular and charting conventions; if no chart library is installed, do not assume a wrapper such as `ngx-echarts` is available.

- Install the `echarts` npm package explicitly before importing it. For bundle-sensitive applications, prefer `echarts/core` and registered subcomponents/renderers over importing the full package; for a charting prototype or simpler application, `import * as echarts from 'echarts'` is acceptable.
- Give each chart a dedicated host element with explicit or computed dimensions. Initialize it only after that element is available (normally after Angular view initialization), using `echarts.init(hostElement)`.
- Treat ECharts options as declarative, typed configuration and update them through `chart.setOption(...)`. Recreate or use `notMerge: true` only when the option structure or axes legitimately need replacement; prefer incremental updates for changing data.
- Dispose charts when their host component is destroyed, and remove or disconnect resize observers. Recreate or resize charts appropriately when the host dimensions or responsive layout change.
- Use Angular lifecycle hooks and change-detection conventions safely: initialize in `ngAfterViewInit`, update after data changes, and avoid starting initialization or teardown in the same lifecycle phase in ways that race with view creation.
- Keep chart code in a focused component or chart adapter. Map API/domain models to ECharts series and axes at the boundary rather than exposing chart options throughout services or domain code.
- Use stable keys or names for series and data updates when practical, and avoid mutating the previously supplied option object unexpectedly.
- For financial charts, format currency and precision in `axisLabel`, `tooltip`, and `label` formatters without performing monetary calculations in ECharts or JavaScript floating-point code. Keep the project's established decimal/currency representation and rounding policy for calculations.
- Handle loading, empty, error, and partial-data states explicitly in Angular rather than relying on chart defaults. Do not imply continuity or completeness across missing observations.
- Provide accessible alternatives: descriptive chart text or a concise data summary/table, meaningful title/ARIA text, keyboard-accessible controls where applicable, and visual encodings that do not rely on color alone.
- Account for ECharts canvas/SVG rendering and responsive sizing in tests. Focus tests on Angular data-to-option mapping and chart lifecycle behavior; browser tests may verify rendering and user interactions when chart behavior is user-facing.

Example direct integration shape:

```typescript
import { AfterViewInit, Component, ElementRef, OnDestroy, viewChild } from '@angular/core';
import * as echarts from 'echarts';

@Component({
  template: '<div #chartHost class="chart-host"></div>',
})
export class WealthChartComponent implements AfterViewInit, OnDestroy {
  readonly chartHost = viewChild.required<ElementRef<HTMLDivElement>>('chartHost');
  private chart?: echarts.ECharts;
  private resizeObserver?: ResizeObserver;

  ngAfterViewInit(): void {
    const host = this.chartHost().nativeElement;
    this.chart = echarts.init(host);
    this.resizeObserver = new ResizeObserver(() => this.chart?.resize());
    this.resizeObserver.observe(host);

    this.chart.setOption({
      title: { text: 'Wealth over time' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value' },
      series: [{ type: 'line', data: [] }],
    });
  }

  ngOnDestroy(): void {
    this.resizeObserver?.disconnect();
    this.chart?.dispose();
  }
}
```

The example is illustrative, not a mandate to use full-package imports or a particular Angular signal/view query API. Adapt names and lifecycle code to the repository version and current conventions.

## PostgreSQL

- Design schemas, constraints, indexes, and migrations for the application's access patterns.
- Prefer migrations managed by the project's migration tool; do not apply ad hoc schema changes.
- Use PostgreSQL types and constraints deliberately; avoid weakening domain invariants to fit an ORM.
- Index columns supporting frequent filters and joins, but avoid redundant or write-heavy indexes.
- Use parameterized queries or ORM bindings; never concatenate untrusted SQL.
- Consider uniqueness, nullability, referential integrity, transactions, and concurrency.
- Analyze query plans for slow or high-volume operations when PostgreSQL behavior is relevant.

## Cross-layer workflow

1. Inspect the Angular feature structure, Quarkus resources/services/extensions, persistence entities/repositories, database migrations, and existing tests.
2. Identify the data flow and API contract from UI to PostgreSQL.
3. Make compatible backend and frontend changes together when the feature crosses layers.
4. Keep DTO/entity/UI model boundaries intentional; do not expose persistence entities directly when it leaks mapping or security details.
5. Run the narrowest relevant Angular and Maven/Gradle checks, then broader tests for affected flows.
6. Report changed components, API/schema impact, and exact validation performed.

## API and schema change checklist

- Confirm expected status codes, payload shapes, validation, pagination, and error responses.
- Update Angular request/response types and mappings.
- Update backend DTO/REST validation and exception handling.
- Update Hibernate mappings and PostgreSQL migrations only when persistence semantics change.
- Review security, tenant/user scoping, and authorization for every affected endpoint.
- Add or update focused backend, frontend, migration, and end-to-end tests as applicable.

## Validation

- Backend: use the project's Quarkus Maven/Gradle test, dev, build, and packaging commands.
- Frontend: use the project's Angular test, lint, type-check, and build commands.
- Database: apply migrations in the project-supported test environment and verify constraints/query behavior.
- Integration: run the smallest test or request flow covering the changed end-to-end path.
- Call out unavailable tools, environment prerequisites, or tests that could not be run.
