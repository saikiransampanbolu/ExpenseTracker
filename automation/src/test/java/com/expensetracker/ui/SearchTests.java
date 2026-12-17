package com.expensetracker.ui;

import com.expensetracker.support.BaseUiTest;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UI tests for EPMCDMETST-55897 / EPMCDMETST-58649
 * Search expenses by note text.
 */
@Tag("search")
@Tag("regression")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SearchTests extends BaseUiTest {

    // -------------------------------------------------------------------------
    // TC-SEARCH-001  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    @Tag("smoke")
    void searchByKeyword_returnsMatchingNotes() {
        listPage.navigateWithFilters(null, null, null, "coffee");

        assertThat(listPage.rowCount()).isGreaterThan(0);
        assertThat(listPage.listContains("coffee beans")).isTrue();
        assertThat(listPage.listContains("metro card")).isFalse();
    }

    // -------------------------------------------------------------------------
    // TC-SEARCH-002  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(2)
    void searchKeyword_isCaseInsensitive() {
        listPage.navigateWithFilters(null, null, null, "COFFEE");

        assertThat(listPage.rowCount()).isGreaterThan(0);
        assertThat(listPage.listContains("coffee beans")).isTrue();
    }

    // -------------------------------------------------------------------------
    // TC-SEARCH-003  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(3)
    @Tag("smoke")
    void searchNoMatches_showsEmptyState() {
        listPage.navigateWithFilters(null, null, null, "nonexistent_keyword_xyz");

        assertThat(listPage.rowCount()).isEqualTo(0);
        assertThat(listPage.emptyState().count()).isGreaterThan(0);
    }

    // -------------------------------------------------------------------------
    // TC-SEARCH-004  P0
    // -------------------------------------------------------------------------

    @Test
    @Order(4)
    void clearSearch_restoresFullList() {
        listPage.navigateWithFilters(null, null, null, "coffee");
        int filteredCount = listPage.rowCount();

        listPage.navigate();
        int allCount = listPage.rowCount();

        assertThat(allCount).isGreaterThan(filteredCount);
    }

    // -------------------------------------------------------------------------
    // TC-SEARCH-005  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(5)
    void searchWithMultipleWords_matchesPhrase() {
        listPage.navigateWithFilters(null, null, null, "metro card");

        assertThat(listPage.rowCount()).isGreaterThan(0);
        assertThat(listPage.listContains("metro card")).isTrue();
    }

    // -------------------------------------------------------------------------
    // TC-SEARCH-006  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(6)
    void searchWithEmptyNotes_emptyNotesNotIncluded() {
        seeder.reset();
        seeder.seedWithEmptyNotes();
        listPage.navigateWithFilters(null, null, null, "taxi");

        assertThat(listPage.rowCount()).isEqualTo(1);
        assertThat(listPage.listContains("taxi")).isTrue();
    }

    // -------------------------------------------------------------------------
    // TC-SEARCH-007  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(7)
    void searchCombinedWithCategory_narrowsResults() {
        listPage.navigateWithFilters(null, null, "Food", "dinner");

        assertThat(listPage.rowCount()).isEqualTo(1);
        assertThat(listPage.listContains("dinner")).isTrue();
        assertThat(listPage.listContains("coffee beans")).isFalse();
    }

    // -------------------------------------------------------------------------
    // TC-SEARCH-008  P1  security
    // -------------------------------------------------------------------------

    @Test
    @Order(8)
    @Tag("security")
    void searchWithSpecialCharacters_doesNotBreakPage() {
        listPage.navigateWithFilters(null, null, null, "%'_");

        assertThat(listPage.rowCount()).isGreaterThanOrEqualTo(0);
        assertThat(page.title()).containsIgnoringCase("Expense");
    }

    // -------------------------------------------------------------------------
    // TC-SEARCH-009  P1  security
    // -------------------------------------------------------------------------

    @Test
    @Order(9)
    @Tag("security")
    void searchWithScriptTag_pageSafelyHandled() {
        listPage.navigateWithFilters(null, null, null, "<script>alert(1)</script>");

        assertThat(page.title()).containsIgnoringCase("Expense");
        assertThat(listPage.rowCount()).isGreaterThanOrEqualTo(0);
    }

    // -------------------------------------------------------------------------
    // TC-SEARCH-010  P1
    // -------------------------------------------------------------------------

    @Test
    @Order(10)
    void searchByPartialSubstring_returnsContainingNotes() {
        listPage.navigateWithFilters(null, null, null, "Market");

        assertThat(listPage.rowCount()).isGreaterThan(0);
        assertThat(listPage.listContains("Groceries at Market")).isTrue();
    }
}
