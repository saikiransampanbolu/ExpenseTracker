package com.expensetracker.api;

import com.expensetracker.support.BaseApiTest;
import com.microsoft.playwright.APIResponse;
import org.junit.jupiter.api.*;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * API / integration tests for EPMCDMETST-55895 / EPMCDMETST-58648 / EPMCDMETST-58649.
 * Uses Playwright APIRequestContext to exercise the Flask list endpoint
 * with filter and search query parameters.
 */
@Tag("api")
@Tag("filter")
@Tag("regression")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ListFilterApiTests extends BaseApiTest {

    // -------------------------------------------------------------------------
    // TC-API-FILTER-001  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    @Tag("smoke")
    void getList_withDateRange_returns200AndOnlyInRangeExpenses() {
        APIResponse response = api.get("/", params(
                "start_date", "2026-02-01",
                "end_date",   "2026-02-28"));

        assertThat(response.status()).isEqualTo(200);
        String body = response.text();
        assertThat(body).contains("Groceries at Market");
        assertThat(body).contains("electric bill");
        assertThat(body).doesNotContain("coffee beans");
        assertThat(body).doesNotContain("metro card");
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-002  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(2)
    @Tag("smoke")
    void getList_withCategoryParam_returnsOnlyMatchingCategory() {
        APIResponse response = api.get("/", params("category", "Food"));

        assertThat(response.status()).isEqualTo(200);
        String body = response.text();
        assertThat(body).contains("coffee beans");
        assertThat(body).contains("Groceries at Market");
        assertThat(body).contains("dinner");
        assertThat(body).doesNotContain("metro card");
        assertThat(body).doesNotContain("electric bill");
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-003  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(3)
    @Tag("smoke")
    void getList_withSearchParam_returnsMatchingNotes() {
        APIResponse response = api.get("/", params("q", "coffee"));

        assertThat(response.status()).isEqualTo(200);
        String body = response.text();
        assertThat(body).contains("coffee beans");
        assertThat(body).doesNotContain("metro card");
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-004  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(4)
    void getList_withAllParams_returnsIntersection() {
        APIResponse response = api.get("/", params(
                "start_date", "2026-02-01",
                "end_date",   "2026-03-31",
                "category",   "Food",
                "q",          "dinner"));

        assertThat(response.status()).isEqualTo(200);
        String body = response.text();
        assertThat(body).contains("dinner");
        assertThat(body).doesNotContain("coffee beans");
        assertThat(body).doesNotContain("Groceries at Market");
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-005  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(5)
    void getList_noMatchingFilters_returns200WithEmptyResults() {
        APIResponse response = api.get("/", params(
                "start_date", "2020-01-01",
                "end_date",   "2020-01-31"));

        assertThat(response.status()).isEqualTo(200);
        String body = response.text();
        assertThat(body).doesNotContain("coffee beans");
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-006  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(6)
    void getList_withStartDateOnly_returnsOnAndAfter() {
        APIResponse response = api.get("/", params("start_date", "2026-03-01"));

        assertThat(response.status()).isEqualTo(200);
        String body = response.text();
        assertThat(body).contains("movie night");
        assertThat(body).contains("dinner");
        assertThat(body).doesNotContain("coffee beans");
        assertThat(body).doesNotContain("electric bill");
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-007  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(7)
    void getList_withEndDateOnly_returnsOnAndBefore() {
        APIResponse response = api.get("/", params("end_date", "2026-01-31"));

        assertThat(response.status()).isEqualTo(200);
        String body = response.text();
        assertThat(body).contains("coffee beans");
        assertThat(body).contains("metro card");
        assertThat(body).doesNotContain("Groceries at Market");
        assertThat(body).doesNotContain("movie night");
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-008  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(8)
    void getList_withUnknownCategory_returns200WithEmptyResults() {
        APIResponse response = api.get("/", params("category", "NonExistent"));

        assertThat(response.status()).isEqualTo(200);
        String body = response.text();
        assertThat(body).doesNotContain("coffee beans");
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-009  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(9)
    void getList_withInvalidDateParam_doesNotReturn500() {
        APIResponse response = api.get("/", params("start_date", "not-a-date"));

        assertThat(response.status()).isNotEqualTo(500);
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-010  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(10)
    void getList_withUrlEncodedSearch_matchesNoteWithSpace() {
        APIResponse response = api.get("/", params("q", "coffee beans"));

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.text()).contains("coffee beans");
    }

    // -------------------------------------------------------------------------
    // TC-API-FILTER-011  P1  search case-insensitivity
    // -------------------------------------------------------------------------

    @Test
    @Order(11)
    void getList_searchCaseInsensitive_matchesUppercase() {
        APIResponse response = api.get("/", params("q", "MARKET"));

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.text()).contains("Groceries at Market");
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
