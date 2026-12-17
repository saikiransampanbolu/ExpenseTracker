package com.expensetracker.ui;

import com.expensetracker.support.BaseUiTest;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UI tests for EPMCDMETST-55896 / EPMCDMETST-58648
 * Filter expenses by date range and category.
 */
@Tag("filter")
@Tag("regression")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FilterTests extends BaseUiTest {

    // -------------------------------------------------------------------------
    // TC-FILTER-001  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    @Tag("smoke")
    void filterByDateRange_returnsOnlyItemsInRange() {
        listPage.navigateWithFilters("2026-02-01", "2026-02-28", null, null);

        List<String> dates = listPage.dateValues();
        assertThat(dates).isNotEmpty();
        assertThat(dates).allMatch(d -> d.compareTo("2026-02-01") >= 0 && d.compareTo("2026-02-28") <= 0);
        assertThat(listPage.listContains("coffee beans")).isFalse();
        assertThat(listPage.listContains("metro card")).isFalse();
    }

    // -------------------------------------------------------------------------
    // TC-FILTER-002  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(2)
    @Tag("smoke")
    void filterByStartDateOnly_returnsExpensesOnAndAfter() {
        listPage.navigateWithFilters("2026-03-01", null, null, null);

        List<String> dates = listPage.dateValues();
        assertThat(dates).isNotEmpty();
        assertThat(dates).allMatch(d -> d.compareTo("2026-03-01") >= 0);
    }

    // -------------------------------------------------------------------------
    // TC-FILTER-003  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(3)
    void filterByEndDateOnly_returnsExpensesOnAndBefore() {
        listPage.navigateWithFilters(null, "2026-01-31", null, null);

        List<String> dates = listPage.dateValues();
        assertThat(dates).isNotEmpty();
        assertThat(dates).allMatch(d -> d.compareTo("2026-01-31") <= 0);
    }

    // -------------------------------------------------------------------------
    // TC-FILTER-004  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(4)
    @Tag("smoke")
    void filterByCategoryOnly_returnsOnlySelectedCategory() {
        listPage.navigateWithFilters(null, null, "Food", null);

        List<String> categories = listPage.categoryValues();
        assertThat(categories).isNotEmpty();
        assertThat(categories).allMatch(c -> c.contains("Food"));
        assertThat(listPage.listContains("metro card")).isFalse();
        assertThat(listPage.listContains("electric bill")).isFalse();
    }

    // -------------------------------------------------------------------------
    // TC-FILTER-005  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(5)
    void filterByDateRangeAndCategory_returnsIntersection() {
        listPage.navigateWithFilters("2026-02-01", "2026-02-28", "Food", null);

        List<String> dates      = listPage.dateValues();
        List<String> categories = listPage.categoryValues();
        assertThat(dates).isNotEmpty();
        assertThat(dates).allMatch(d -> d.compareTo("2026-02-01") >= 0 && d.compareTo("2026-02-28") <= 0);
        assertThat(categories).allMatch(c -> c.contains("Food"));
    }

    // -------------------------------------------------------------------------
    // TC-FILTER-006  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(6)
    void noMatchingFilters_showsEmptyState() {
        listPage.navigateWithFilters("2020-01-01", "2020-01-31", null, null);

        assertThat(listPage.rowCount()).isEqualTo(0);
        assertThat(listPage.emptyState().count()).isGreaterThan(0);
    }

    // -------------------------------------------------------------------------
    // TC-FILTER-007  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(7)
    void boundaryDatesAreInclusive() {
        seeder.reset();
        seeder.seedBoundaryDates();
        listPage.navigateWithFilters("2026-02-01", "2026-02-28", null, null);

        List<String> dates = listPage.dateValues();
        assertThat(dates).contains("2026-02-01");
        assertThat(dates).contains("2026-02-28");
        assertThat(dates).doesNotContain("2026-03-01");
    }

    // -------------------------------------------------------------------------
    // TC-FILTER-008  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(8)
    void clearFilters_restoresFullList() {
        listPage.navigateWithFilters("2026-01-01", "2026-01-31", null, null);
        int filteredCount = listPage.rowCount();

        listPage.navigate();
        int allCount = listPage.rowCount();

        assertThat(allCount).isGreaterThan(filteredCount);
        assertThat(allCount).isEqualTo(6);
    }

    // -------------------------------------------------------------------------
    // TC-FILTER-009  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(9)
    void unknownCategory_returnsEmptyResultWithoutError() {
        listPage.navigateWithFilters(null, null, "NonExistent", null);

        assertThat(listPage.rowCount()).isEqualTo(0);
        assertThat(page.title()).containsIgnoringCase("Expense");
    }

    // -------------------------------------------------------------------------
    // TC-FILTER-010  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(10)
    void combinedAllFilters_narrowsToExactMatch() {
        listPage.navigateWithFilters("2026-02-01", "2026-03-31", "Food", "dinner");

        assertThat(listPage.rowCount()).isEqualTo(1);
        assertThat(listPage.listContains("dinner")).isTrue();
    }
}
