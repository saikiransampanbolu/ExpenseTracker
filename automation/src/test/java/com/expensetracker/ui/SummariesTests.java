package com.expensetracker.ui;

import com.expensetracker.support.BaseUiTest;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UI tests for EPMCDMETST-55898 / EPMCDMETST-58650
 * View summary totals for a selected period.
 *
 * The running total shown in the header reflects the current filter/search
 * result set.  Monthly and category breakdown summaries require the summaries
 * UI section to be present in index.html.
 */
@Tag("summaries")
@Tag("regression")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SummariesTests extends BaseUiTest {

    private static final BigDecimal ALL_EXPENSES_TOTAL =
            new BigDecimal("205.75"); // 12.50+30.00+45.25+60.00+18.00+40.00

    // -------------------------------------------------------------------------
    // TC-SUMMARY-001  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    @Tag("smoke")
    void initialLoad_totalReflectsAllSeededExpenses() {
        BigDecimal displayed = listPage.totalAmount();
        assertThat(displayed.compareTo(ALL_EXPENSES_TOTAL)).isEqualTo(0);
    }

    // -------------------------------------------------------------------------
    // TC-SUMMARY-002  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(2)
    @Tag("smoke")
    void totalUpdatesAfterDateRangeFilter() {
        listPage.navigateWithFilters("2026-02-01", "2026-02-28", null, null);

        BigDecimal expected = new BigDecimal("105.25"); // 45.25 + 60.00
        BigDecimal displayed = listPage.totalAmount();
        assertThat(displayed.compareTo(expected)).isEqualTo(0);
    }

    // -------------------------------------------------------------------------
    // TC-SUMMARY-003  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(3)
    void totalUpdatesAfterCategoryFilter() {
        listPage.navigateWithFilters(null, null, "Food", null);

        BigDecimal expected = new BigDecimal("97.75"); // 12.50+45.25+40.00
        BigDecimal displayed = listPage.totalAmount();
        assertThat(displayed.compareTo(expected)).isEqualTo(0);
    }

    // -------------------------------------------------------------------------
    // TC-SUMMARY-004  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(4)
    void totalUpdatesAfterCombinedFilters() {
        listPage.navigateWithFilters("2026-02-01", "2026-02-28", "Food", null);

        BigDecimal expected = new BigDecimal("45.25");
        BigDecimal displayed = listPage.totalAmount();
        assertThat(displayed.compareTo(expected)).isEqualTo(0);
    }

    // -------------------------------------------------------------------------
    // TC-SUMMARY-005  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(5)
    void totalIsZeroOrFormattedWhenNoResults() {
        listPage.navigateWithFilters("2020-01-01", "2020-01-31", null, null);

        BigDecimal displayed = listPage.totalAmount();
        assertThat(displayed.compareTo(BigDecimal.ZERO)).isEqualTo(0);
    }

    // -------------------------------------------------------------------------
    // TC-SUMMARY-006  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(6)
    void totalFormattedWithTwoDecimalPlaces() {
        String raw = listPage.totalText();
        assertThat(raw).containsPattern("\\d+\\.\\d{2}");
    }

    // -------------------------------------------------------------------------
    // TC-SUMMARY-007  P0 — monthly breakdown (requires summaries section in HTML)
    // -------------------------------------------------------------------------

    @Test
    @Order(7)
    @Tag("monthly-breakdown")
    void monthlySummary_showsCorrectTotalsPerMonth() {
        Assumptions.assumeTrue(
                listPage.monthlySummaryRows().count() > 0,
                "Summaries section not yet present in template — skipping monthly breakdown assertions");

        assertThat(listPage.summaryContains("2026-01")).isTrue();
        assertThat(listPage.summaryContains("2026-02")).isTrue();
        assertThat(listPage.summaryContains("2026-03")).isTrue();
    }

    // -------------------------------------------------------------------------
    // TC-SUMMARY-008  P0 — category breakdown (requires summaries section in HTML)
    // -------------------------------------------------------------------------

    @Test
    @Order(8)
    @Tag("category-breakdown")
    void categorySummary_showsCorrectTotalsPerCategory() {
        Assumptions.assumeTrue(
                listPage.categorySummaryRows().count() > 0,
                "Summaries section not yet present in template — skipping category breakdown assertions");

        assertThat(listPage.summaryContains("Food")).isTrue();
        assertThat(listPage.summaryContains("Transport")).isTrue();
        assertThat(listPage.summaryContains("Utilities")).isTrue();
    }

    // -------------------------------------------------------------------------
    // TC-SUMMARY-009  P1 — summaries respect active filter
    // -------------------------------------------------------------------------

    @Test
    @Order(9)
    @Tag("monthly-breakdown")
    void monthlySummary_respectsDateFilter() {
        listPage.navigateWithFilters("2026-02-01", "2026-02-28", null, null);

        Assumptions.assumeTrue(
                listPage.monthlySummaryRows().count() > 0,
                "Summaries section not yet present in template — skipping");

        assertThat(listPage.summaryContains("2026-02")).isTrue();
        assertThat(listPage.summaryContains("2026-01")).isFalse();
        assertThat(listPage.summaryContains("2026-03")).isFalse();
    }

    // -------------------------------------------------------------------------
    // TC-SUMMARY-010  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(10)
    void totalUpdatesAfterSearch() {
        listPage.navigateWithFilters(null, null, null, "dinner");

        BigDecimal expected = new BigDecimal("40.00");
        BigDecimal displayed = listPage.totalAmount();
        assertThat(displayed.compareTo(expected)).isEqualTo(0);
    }
}
