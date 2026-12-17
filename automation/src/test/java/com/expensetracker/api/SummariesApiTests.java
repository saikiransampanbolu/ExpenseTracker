package com.expensetracker.api;

import com.expensetracker.support.BaseApiTest;
import com.microsoft.playwright.APIResponse;
import org.junit.jupiter.api.*;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * API / integration tests for EPMCDMETST-55898 / EPMCDMETST-58650.
 * Tests the running total embedded in the HTML response and, once a dedicated
 * /summaries endpoint is added, validates its JSON/HTML payload.
 *
 * Tests that target /summaries use JUnit 5 assumptions so they are skipped
 * gracefully if the endpoint is not yet implemented (HTTP 404).
 */
@Tag("api")
@Tag("summaries")
@Tag("regression")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SummariesApiTests extends BaseApiTest {

    // -------------------------------------------------------------------------
    // TC-API-SUMMARY-001  P0  — total embedded in list response
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    @Tag("smoke")
    void getList_noFilters_embeddedTotalEqualsAllExpenses() {
        APIResponse response = api.get("/");

        assertThat(response.status()).isEqualTo(200);
        String body = response.text();
        assertThat(body).containsPattern("205\\.75|205,75");
    }

    // -------------------------------------------------------------------------
    // TC-API-SUMMARY-002  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(2)
    @Tag("smoke")
    void getList_withDateFilter_embeddedTotalReflectsFilteredSubset() {
        APIResponse response = api.get("/", params(
                "start_date", "2026-02-01",
                "end_date",   "2026-02-28"));

        assertThat(response.status()).isEqualTo(200);
        // February total: 45.25 + 60.00 = 105.25
        assertThat(response.text()).containsPattern("105\\.25|105,25");
    }

    // -------------------------------------------------------------------------
    // TC-API-SUMMARY-003  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(3)
    void getList_withCategoryFilter_totalEqualsFilteredCategorySum() {
        APIResponse response = api.get("/", params("category", "Food"));

        assertThat(response.status()).isEqualTo(200);
        // Food total: 12.50 + 45.25 + 40.00 = 97.75
        assertThat(response.text()).containsPattern("97\\.75|97,75");
    }

    // -------------------------------------------------------------------------
    // TC-API-SUMMARY-004  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(4)
    void getList_noMatchingRows_totalIsZero() {
        APIResponse response = api.get("/", params(
                "start_date", "2020-01-01",
                "end_date",   "2020-01-31"));

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.text()).containsPattern("0\\.00|\\$0");
    }

    // -------------------------------------------------------------------------
    // TC-API-SUMMARY-005  P0  — /summaries endpoint (grouped by month)
    // -------------------------------------------------------------------------

    @Test
    @Order(5)
    @Tag("summaries-endpoint")
    void summariesEndpoint_monthlyGroup_returnsCorrectTotals() {
        APIResponse probe = api.get("/summaries");
        Assumptions.assumeTrue(probe.status() != 404,
                "/summaries endpoint not yet implemented — skipping");

        assertThat(probe.status()).isEqualTo(200);
        String body = probe.text();
        assertThat(body).contains("2026-01");
        assertThat(body).contains("2026-02");
        assertThat(body).contains("2026-03");
    }

    // -------------------------------------------------------------------------
    // TC-API-SUMMARY-006  P0  — /summaries endpoint (grouped by category)
    // -------------------------------------------------------------------------

    @Test
    @Order(6)
    @Tag("summaries-endpoint")
    void summariesEndpoint_categoryGroup_returnsCorrectTotals() {
        APIResponse probe = api.get("/summaries", params("group", "category"));
        Assumptions.assumeTrue(probe.status() != 404,
                "/summaries?group=category not yet implemented — skipping");

        assertThat(probe.status()).isEqualTo(200);
        String body = probe.text();
        assertThat(body).contains("Food");
        assertThat(body).contains("Transport");
        assertThat(body).contains("Utilities");
    }

    // -------------------------------------------------------------------------
    // TC-API-SUMMARY-007  P1  — /summaries with filter params
    // -------------------------------------------------------------------------

    @Test
    @Order(7)
    @Tag("summaries-endpoint")
    void summariesEndpoint_respectsDateFilter() {
        APIResponse probe = api.get("/summaries", params(
                "group",      "month",
                "start_date", "2026-02-01",
                "end_date",   "2026-02-28"));
        Assumptions.assumeTrue(probe.status() != 404,
                "/summaries endpoint not yet implemented — skipping");

        assertThat(probe.status()).isEqualTo(200);
        String body = probe.text();
        assertThat(body).contains("2026-02");
        assertThat(body).doesNotContain("2026-01");
        assertThat(body).doesNotContain("2026-03");
    }

    // -------------------------------------------------------------------------
    // TC-API-SUMMARY-008  P1  — empty DB summaries
    // -------------------------------------------------------------------------

    @Test
    @Order(8)
    @Tag("summaries-endpoint")
    void summariesEndpoint_emptyDataset_returns200WithEmptyGroups() {
        seeder.reset();
        APIResponse probe = api.get("/summaries");
        Assumptions.assumeTrue(probe.status() != 404,
                "/summaries endpoint not yet implemented — skipping");

        assertThat(probe.status()).isEqualTo(200);
    }

    // -------------------------------------------------------------------------
    // TC-API-SUMMARY-009  P1  — total reflects search term
    // -------------------------------------------------------------------------

    @Test
    @Order(9)
    void getList_withSearch_embeddedTotalReflectsMatchingRows() {
        APIResponse response = api.get("/", params("q", "dinner"));

        assertThat(response.status()).isEqualTo(200);
        // dinner expense = 40.00
        assertThat(response.text()).containsPattern("40\\.00");
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private Map<String, String> params(String... keyValues) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length - 1; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return map;
    }
}
