# Test Plan: EPMCDMETST-80406 - Find, Filter, and Summarize Spending

## 1. Overview
Epic: EPMCDMETST-80406 - Find, Filter, and Summarize Spending

Goal: Improve usability by enabling users to filter and search expenses and view monthly summary totals.

Primary UI surfaces (expected):
- Expense list page: filter controls (start date, end date, category), search by note, clear/reset controls
- Monthly summary view: totals grouped by month, ability to drill into a month

Primary API surfaces (expected, HTTP-level):
- GET expense list endpoint supports query params: start_date, end_date, category, q
- Monthly summary endpoint or server-rendered view backed by an endpoint/query

## 2. Scope
### In scope
- UI functional testing using Playwright Java with JUnit 5
- API integration testing at HTTP level for filtering/searching and monthly summary
- Validation and error handling specific to these workflows
- Basic functional accessibility assertions that affect usage (e.g., visible labels, keyboard operability of controls)

### Out of scope
- Authentication/authorization (covered by separate epic)
- Budgets, exports, multi-user, advanced analytics
- Performance/load testing beyond basic functional timeouts

## 3. Assumptions and Dependencies
- Application runs in a test environment with a known base URL.
- Expense list view exists and renders expenses in a stable DOM structure (table or list).
- Filtering/searching is either client-side or server-side, but results reflect the query parameters.
- Category values are provided via a select/dropdown or validated free-text input; supported categories are known or discoverable.
- Monthly summary is accessible via navigation link/button and provides month grouping.

Open questions (to confirm during implementation):
- Exact routes/URLs (e.g., /, /expenses, /summary/monthly)
- Whether filter/search submits via GET (query string) or POST
- Date format expected by backend (YYYY-MM-DD presumed)
- Whether monthly drill-down navigates to filtered list or dedicated details page

## 4. Test Approach
### UI automation approach (Playwright Java + JUnit 5)
- Follow Page Object Model (POM) for pages:
  - ExpensesListPage: add expense helper (if present), filter controls, search controls, list/table accessors
  - MonthlySummaryPage: month rows, totals, drill-down action
- Use deterministic seeded data: create expenses via UI setup (or via API when available) before assertions.
- Use test isolation: each test creates its own unique notes (e.g., UUID suffix) and cleans up if delete exists.

### API integration approach (HTTP-level)
- Use Java HTTP client to call application endpoints.
- Validate:
  - Status codes
  - Response content type
  - Response body contains expected expenses (for HTML) or expected JSON fields (if API returns JSON)
  - Query parameter handling, including encoding of q

### Environments
- Local dev: http://localhost:<port>
- CI environment: ephemeral instance started before tests
- Database: SQLite with separate test DB file per run (preferred)

## 5. Test Data
Create a fixed matrix of expenses spanning:
- Multiple months (at least 3 months):
  - 2026-01-05, category Food, note "coffee <id>", amount 4.50
  - 2026-01-20, category Transport, note "bus pass <id>", amount 30.00
  - 2026-02-02, category Food, note "groceries <id>", amount 55.10
  - 2026-02-14, category Utilities, note "electric bill <id>", amount 80.00
  - 2026-03-01, category Food, note "lunch <id>", amount 12.00
- Edge dates for inclusive boundaries:
  - start date equals an expense date
  - end date equals an expense date
- Notes with special characters for search:
  - "coffee+latte <id>" (plus)
  - "rent & fees <id>" (ampersand)

## 6. UI Test Scenarios

### 6.1 Filter expenses by date range and category (Story: EPMCDMETST-80407)
Positive:
1. Apply date range filter (inclusive boundaries)
   - Set start_date=2026-02-01, end_date=2026-02-28
   - Assert only February expenses are visible
2. Apply category filter only
   - Select category=Food
   - Assert only Food rows visible
3. Apply combined date range + category
   - start_date=2026-02-01, end_date=2026-03-31, category=Food
   - Assert only Food expenses within Feb-Mar
4. Clear filters
   - With active filters, click Clear/Reset
   - Assert full list returns (at least seeded expenses count)

Negative / validation / robustness:
5. Start date after end date
   - start_date=2026-03-10, end_date=2026-02-01
   - Expected: clear validation message OR no results with indication; must not crash
6. Invalid date format input (if free-text)
   - Input 2026-13-40
   - Expected: validation message; filter not applied
7. Unknown category (if free-text)
   - Input category=NonExisting
   - Expected: no results or validation; must not error
8. Filter persistence on navigation/refresh
   - Apply filter, refresh page
   - Assert filter controls reflect current state and results remain consistent

Navigation/UX:
9. Filter action triggers results update
   - Apply filter
   - Assert URL query string reflects filter params if GET-based
   - Assert results update without duplicating rows

Accessibility-functional:
10. Filter controls have associated labels
   - Assert start/end date and category inputs are accessible by label
11. Keyboard operability
   - Tab to filter controls, apply with Enter/Space
   - Assert results update


### 6.2 Search expenses by note text (Story: EPMCDMETST-80408)
Positive:
1. Search by keyword partial match
   - Search "coffee"
   - Assert rows containing note "coffee" appear
2. Search is case-insensitive (if expected)
   - Search "COFFEE"
   - Assert same results as "coffee" OR document expected behavior
3. Search with special characters
   - Search "rent & fees"
   - Assert matching note appears (proper encoding)

No results:
4. Search yields no matches
   - Search "no-such-note-<id>"
   - Assert a clear "no results" state is visible

Reset:
5. Clear search term
   - Clear input and submit or click clear
   - Assert full list returns

Combined with filters:
6. Apply category filter + search
   - category=Food, search="groceries"
   - Assert only matching rows

Robustness:
7. Very long search string
   - 500+ chars
   - Expected: handled gracefully (validation or no results), no server error

Accessibility-functional:
8. Search input has label/placeholder and is focusable
9. "No results" state is announced/visible (e.g., role=status or visible text)


### 6.3 View monthly spending summary (Story: EPMCDMETST-80409)
Positive:
1. Monthly summary shows grouped totals
   - Navigate to monthly summary
   - Assert months for Jan 2026, Feb 2026, Mar 2026 present
   - Assert totals equal sum of seeded expenses per month (within rounding rules)
2. Drill-down into a month
   - Click/select Feb 2026
   - Assert contributing expenses list displayed and matches the month
3. Totals reflect latest data
   - Add a new expense in Feb 2026 (amount 10.00)
   - Revisit summary
   - Assert Feb total increased by 10.00
   - Delete that expense (if workflow exists) and confirm total decreases

Negative / edge:
4. Empty state
   - With no expenses in DB, navigate to summary
   - Assert clear empty state (no months) and no error
5. Rounding/formatting
   - Expenses with decimals
   - Assert displayed totals follow expected formatting (2 decimals) and math is correct
6. Large month list
   - Seed 12+ months
   - Assert page renders and navigation works (pagination/scroll if present)

Navigation:
7. Back navigation from drill-down
   - From month details, go back
   - Assert returns to summary with state preserved

Accessibility-functional:
8. Month rows are interactive elements (button/link) with accessible name

## 7. API Integration Test Scenarios (HTTP-level)

Note: Exact endpoints to be confirmed. If the app is server-rendered HTML, assertions validate HTML contains expected rows/totals.

### 7.1 Expense list filtering endpoint
1. GET list without params returns all seeded expenses
   - GET /? (or /expenses)
   - 200 OK; body contains all unique notes
2. GET list with date range
   - GET /?start_date=2026-02-01&end_date=2026-02-28
   - 200 OK; contains Feb notes; does not contain Jan/Mar notes
3. GET list with category
   - GET /?category=Food
   - 200 OK; contains Food notes only
4. GET list with q search
   - GET /?q=coffee
   - 200 OK; contains coffee note only
5. Combined params precedence
   - GET /?start_date=2026-02-01&end_date=2026-03-31&category=Food&q=lunch
   - 200 OK; contains only lunch in Food within range

Validation/error handling:
6. Invalid date format
   - GET /?start_date=bad-date
   - Expect 400 with message OR 200 with no filtering but must be consistent and documented
7. start_date > end_date
   - GET /?start_date=2026-03-10&end_date=2026-02-01
   - Expect 400 OR empty result; must not 500
8. Unknown category
   - GET /?category=NonExisting
   - Expect 200 with empty results OR 400; must not 500
9. Encoding of q
   - GET /?q=rent%20%26%20fees
   - 200 OK; matches note

### 7.2 Monthly summary endpoint/view
1. GET monthly summary returns grouped totals
   - GET /summary/monthly (or equivalent)
   - 200 OK; body includes month labels and totals
2. Drill-down link endpoint for a month
   - Follow link for Feb 2026 (e.g., /?start_date=...&end_date=... or /summary/monthly/2026-02)
   - 200 OK; contains contributing Feb expenses

Consistency:
3. After creating/deleting an expense, monthly totals update
   - Create expense (via existing add endpoint or DB setup)
   - Re-GET summary and validate totals changed accordingly

Error handling:
4. Month parameter validation (if endpoint uses path params)
   - GET /summary/monthly/2026-13
   - Expect 400/404; must not 500

## 8. Traceability (Stories to Test Scenarios)
- EPMCDMETST-80407 Filter expenses by date range and category
  - UI: 6.1.1-6.1.11
  - API: 7.1.2-7.1.9
- EPMCDMETST-80408 Search expenses by note text
  - UI: 6.2.1-6.2.9
  - API: 7.1.4, 7.1.5, 7.1.9
- EPMCDMETST-80409 View monthly spending summary
  - UI: 6.3.1-6.3.8
  - API: 7.2.1-7.2.4

## 9. Execution Strategy
- Tagging (JUnit 5 tags):
  - @smoke: critical happy paths (filter by date range, search keyword, monthly summary loads)
  - @regression: full suite including negative/edge
- CI:
  - Run @smoke on every PR
  - Run @regression nightly or pre-release
- Flakiness controls:
  - Prefer deterministic waits: wait for network idle or specific DOM change
  - Avoid fixed sleeps
  - Use unique test data per test

## 10. Exit Criteria
- All @smoke tests pass in CI
- No open critical defects for filtering/searching/summary
- Traceability coverage for all acceptance criteria in epic stories
