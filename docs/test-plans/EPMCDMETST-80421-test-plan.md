# Test Plan: EPMCDMETST-80421 - Discoverability: Filtering, Search, and Summaries

## 1. Overview
This test plan covers functional UI testing and API integration testing for Epic EPMCDMETST-80421.

Epic goal: Help users find and understand spending by enabling search/filtering and providing simple summary views beyond an all-time total.

In scope user stories:
- EPMCDMETST-80422 Filter expenses by date range and category
- EPMCDMETST-80423 Search expenses by note text
- EPMCDMETST-80424 View a monthly spending summary

## 2. Scope
### 2.1 In scope
UI:
- Filter controls (start date, end date, category)
- Search control (note text)
- Clear/reset of filters/search
- Monthly summary view (totals by month)
- Navigation from summary to month details
- Display correctness of filtered list and totals

API integration:
- List expenses endpoint query params: start_date, end_date, category, q
- Monthly summary endpoint (if introduced) or equivalent server-side aggregation route
- Input validation and error handling for query params

### 2.2 Out of scope
- Authentication/authorization (covered by a different epic)
- Category management (custom categories)
- CSV export/import
- Performance/load testing (only basic functional non-functional assertions)

## 3. Assumptions and Risks
Assumptions:
- Application exposes an expenses list endpoint (UI and HTTP) that supports query parameters: start_date, end_date, category, q.
- UI will add visible controls to set/apply/clear these parameters.
- Monthly summary is accessible via a dedicated page/route or a section on the main page.

Risks:
- Date handling can be timezone-sensitive; tests must use explicit ISO dates and stable test data.
- Case-insensitive search behavior may differ by database collation; must be asserted explicitly.
- Sorting order may affect UI expectations; assertions should be order-agnostic unless sorting is specified.

## 4. Test Approach
### 4.1 UI automation
Framework: Playwright Java with JUnit 5.

Approach:
- Use deterministic seed data inserted before each test (or per test class) via API calls or direct DB setup (preferred via HTTP if available).
- Validate UI by:
  - Verifying displayed rows match expected records
  - Verifying displayed total reflects filtered scope (if UI total changes with filtering)
  - Verifying URL query string (if implemented) reflects selected filters/search for shareability
  - Verifying clear/reset returns to unfiltered state

Selectors:
- Prefer data-testid attributes; if absent, use stable label/text based selectors.

### 4.2 API integration testing
Approach:
- Use Java HTTP client to call application endpoints in a running test environment.
- Validate:
  - HTTP status codes
  - Response schema basics (JSON keys or HTML content markers depending on endpoint)
  - Correct filtering/search results and summary aggregation
  - Error handling for invalid params

## 5. Test Environments
- Local: developer machine, app running on localhost with an isolated SQLite DB.
- CI: ephemeral environment, start app as part of pipeline, use temporary SQLite file per run.

Configuration assumptions:
- Base URL provided via env var (e.g., BASE_URL).
- Ability to reset database between tests (delete DB file, recreate schema, or dedicated reset route).

## 6. Test Data Needs
Create expenses spanning multiple months and categories and with varied notes:
- Dates: at least 3 months (e.g., 2026-01, 2026-02, 2026-03)
- Categories: e.g., Food, Transport, Utilities
- Notes: include mixed case strings (e.g., "Coffee", "coFFee", "GROCERY")
- Amounts: varied values, including decimals if supported

Example dataset (conceptual):
- 2026-01-05 Food note=Coffee amount=4.50
- 2026-01-20 Transport note=Bus pass amount=25.00
- 2026-02-02 Food note=Grocery amount=60.00
- 2026-02-15 Utilities note=Electric bill amount=90.00
- 2026-03-01 Food note=coffee beans amount=15.75

## 7. UI Test Scenarios (Playwright Java + JUnit 5)

### 7.1 Baseline listing behavior
UI-BASE-01: Expenses page loads and shows all seeded expenses
- Steps: navigate to expenses page
- Expected: all seeded rows present; total shown (if present) equals sum of all

UI-BASE-02: No results state
- Precondition: apply filters that match nothing
- Expected: empty state message/indicator; total is 0 or unchanged per requirements (clarify expected behavior)

### 7.2 Filtering by date range and category (EPMCDMETST-80422)
UI-FILT-01: Filter by start and end date includes boundary dates
- Steps: set start=2026-02-01, end=2026-02-28, apply
- Expected: only Feb expenses shown; those on 02-01 or 02-28 included

UI-FILT-02: Filter by category only
- Steps: select category=Food, apply
- Expected: only Food expenses shown

UI-FILT-03: Combined date range + category
- Steps: start=2026-01-01 end=2026-02-28 category=Food apply
- Expected: only Food in Jan+Feb shown

UI-FILT-04: Clear filters returns full list
- Steps: apply any filter, then click clear/reset
- Expected: all expenses shown again; filter controls reset to defaults

UI-FILT-05: Invalid date range (start > end)
- Steps: start=2026-03-10 end=2026-03-01 apply
- Expected: clear validation message and no server error; list remains unchanged or shows none per spec

UI-FILT-06: Partial date filter (only start date)
- Steps: start=2026-02-01 apply
- Expected: expenses on/after start date shown

UI-FILT-07: Partial date filter (only end date)
- Steps: end=2026-02-28 apply
- Expected: expenses on/before end date shown

### 7.3 Search by note text (EPMCDMETST-80423)
UI-SEARCH-01: Search term returns matching notes
- Steps: enter "Coffee" apply search
- Expected: rows containing Coffee/coffee beans shown

UI-SEARCH-02: Search is case-insensitive
- Steps: search "coFfEe"
- Expected: same results as "coffee"

UI-SEARCH-03: Search + category filter combined
- Steps: category=Food, search=coffee
- Expected: only Food rows with matching note

UI-SEARCH-04: Clear search restores list
- Steps: set search, apply, then clear search
- Expected: full list returns

UI-SEARCH-05: Special characters in search
- Steps: search for term with punctuation (e.g., "bill") and also try "bill%" or "bill_"
- Expected: treated as literal text (no wildcard injection), safe behavior, no server error

### 7.4 Monthly summary (EPMCDMETST-80424)
UI-SUM-01: Monthly summary shows totals grouped by month
- Steps: navigate to monthly summary view
- Expected: months displayed with correct totals matching seeded data

UI-SUM-02: Navigate from month summary to month details
- Steps: click month (e.g., 2026-02)
- Expected: detail view shows only expenses in that month; total matches summary total for that month

UI-SUM-03: Month with no expenses
- Steps: ensure one month in range has no records (seed data accordingly)
- Expected: month omitted or displayed as zero (assert per product decision)

UI-SUM-04: Summary respects active filters (if designed)
- Steps: apply category filter then open summary
- Expected: summary totals reflect filtered scope OR clearly ignore filters (assert per spec)

### 7.5 Navigation and state persistence
UI-NAV-01: Filter/search state preserved on refresh (if URL-based)
- Steps: apply filter/search, refresh page
- Expected: same results shown; controls reflect current state

UI-NAV-02: Back/forward navigation
- Steps: apply filter, navigate to month detail, back
- Expected: returns to summary with same selection

## 8. API Integration Test Scenarios

Note: Exact routes may differ; validate via HTTP-level behavior.

### 8.1 Expenses listing with query parameters
API-LIST-01: Unfiltered list returns all expenses
- Call: GET /expenses (or /) depending on implementation
- Expected: 200; response contains all seeded expenses

API-LIST-02: Filter by start_date and end_date
- Call: GET /expenses?start_date=2026-02-01&end_date=2026-02-28
- Expected: 200; only Feb expenses

API-LIST-03: Filter by category
- Call: GET /expenses?category=Food
- Expected: 200; only Food

API-LIST-04: Search by q is case-insensitive
- Call: GET /expenses?q=coFfEe
- Expected: 200; includes notes matching coffee regardless of case

API-LIST-05: Combined filters
- Call: GET /expenses?category=Food&start_date=2026-01-01&end_date=2026-02-28&q=coffee
- Expected: 200; intersection of all criteria

API-LIST-06: Invalid date format
- Call: GET /expenses?start_date=02-01-2026
- Expected: 400 (preferred) or 200 with explicit error indicator; must not 500

API-LIST-07: start_date > end_date handled
- Call: GET /expenses?start_date=2026-03-10&end_date=2026-03-01
- Expected: 400 (preferred) or empty set with clear message; must not 500

API-LIST-08: Unknown category
- Call: GET /expenses?category=DoesNotExist
- Expected: 200 with empty list (preferred) and no error

API-LIST-09: q special characters are safe
- Call: GET /expenses?q=%25_%27%22
- Expected: 200/400 but not 500; no HTML/SQL injection symptoms

### 8.2 Monthly summary endpoint
API-SUM-01: Summary returns totals grouped by month
- Call: GET /summary/monthly (or similar)
- Expected: 200; months and totals match aggregation of seeded data

API-SUM-02: Summary month detail
- Call: GET /expenses?start_date=2026-02-01&end_date=2026-02-28 (if detail uses list endpoint)
- Expected: 200; matches Feb subset

API-SUM-03: No expenses
- Precondition: empty database
- Call: GET /summary/monthly
- Expected: 200; empty set or months with zero per design

API-SUM-04: Summary with filters (if supported)
- Call: GET /summary/monthly?category=Food
- Expected: 200; aggregation limited to category

### 8.3 Error handling
API-ERR-01: Unexpected server error does not leak stack traces (prod config)
- Call: provoke error (e.g., invalid DB path) in a controlled environment
- Expected: 500 with generic message; no stack trace text in response

## 9. Traceability Matrix
| Jira Story | Acceptance Criteria | Test Scenarios |
|---|---|---|
| EPMCDMETST-80422 | Date range filter shows only in range | UI-FILT-01, API-LIST-02 |
| EPMCDMETST-80422 | Category filter shows only that category | UI-FILT-02, API-LIST-03 |
| EPMCDMETST-80422 | Clear filters restores full list | UI-FILT-04 |
| EPMCDMETST-80423 | Search by note text | UI-SEARCH-01, API-LIST-04 |
| EPMCDMETST-80423 | Case-insensitive matching | UI-SEARCH-02, API-LIST-04 |
| EPMCDMETST-80423 | Clear search restores list | UI-SEARCH-04 |
| EPMCDMETST-80424 | Monthly totals grouped by month | UI-SUM-01, API-SUM-01 |
| EPMCDMETST-80424 | Navigate to month detail | UI-SUM-02, API-SUM-02 |
| EPMCDMETST-80424 | No expenses month shown/omitted | UI-SUM-03, API-SUM-03 |

## 10. Execution Strategy
- Tagging (JUnit 5):
  - @Tag("smoke"): UI-BASE-01, UI-FILT-02, UI-SEARCH-01, UI-SUM-01
  - @Tag("regression"): all scenarios
  - @Tag("api"): API-* scenarios
  - @Tag("ui"): UI-* scenarios

- CI sequence:
  1) Start app with test DB
  2) Run API tests
  3) Run UI tests headless
  4) Collect Playwright traces/screenshots on failure

- Flake control:
  - Avoid timing-based waits; use Playwright auto-wait and explicit assertions.
  - Reset DB between tests to ensure isolation.

## 11. Exit Criteria
- All smoke tests passing
- No critical defects open against filtering/search/summary
- Regression suite passing before release
