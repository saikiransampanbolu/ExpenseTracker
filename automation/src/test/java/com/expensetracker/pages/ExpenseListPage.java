package com.expensetracker.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ExpenseListPage {

    private final Page   page;
    private final String baseUrl;

    public ExpenseListPage(Page page, String baseUrl) {
        this.page    = page;
        this.baseUrl = baseUrl;
    }

    // -------------------------------------------------------------------------
    // Navigation
    // -------------------------------------------------------------------------

    public void navigate() {
        page.navigate(baseUrl + "/");
    }

    /**
     * Navigate directly to the index route with filter/search query params.
     * This exercises the backend filtering logic and works regardless of whether
     * the HTML filter form controls are present.
     */
    public void navigateWithFilters(String startDate, String endDate, String category, String q) {
        StringBuilder url = new StringBuilder(baseUrl + "/?");
        if (startDate != null && !startDate.isEmpty()) url.append("start_date=").append(startDate).append("&");
        if (endDate   != null && !endDate.isEmpty())   url.append("end_date=").append(endDate).append("&");
        if (category  != null && !category.isEmpty())  url.append("category=").append(category).append("&");
        if (q         != null && !q.isEmpty())         url.append("q=").append(q).append("&");
        page.navigate(url.toString());
    }

    // -------------------------------------------------------------------------
    // Filter form controls (present once the filter UI is added to index.html)
    // -------------------------------------------------------------------------

    public void setStartDate(String date) {
        page.fill("[name=start_date].filter-input, #filter-start-date", date);
    }

    public void setEndDate(String date) {
        page.fill("[name=end_date].filter-input, #filter-end-date", date);
    }

    public void selectFilterCategory(String category) {
        page.selectOption("#filter-category", category);
    }

    public void setSearch(String keyword) {
        page.fill("[name=q], #filter-search", keyword);
    }

    public void applyFilters() {
        page.click(".filter-form button[type=submit], #apply-filters");
    }

    public void clearFilters() {
        Locator clearBtn = page.locator(".filter-form a.clear, #clear-filters");
        if (clearBtn.count() > 0) {
            clearBtn.first().click();
        } else {
            navigate();
        }
    }

    // -------------------------------------------------------------------------
    // Add Expense form
    // -------------------------------------------------------------------------

    public void fillAmount(String amount) {
        page.fill("[name=amount]", amount);
    }

    public void selectCategory(String category) {
        page.locator(".add-form [name=category]").selectOption(category);
    }

    public void fillDate(String date) {
        page.fill("[name=expense_date]", date);
    }

    public void fillNote(String note) {
        page.fill("[name=note]", note);
    }

    public void submitAddForm() {
        page.click(".add-form button[type=submit]");
    }

    public void addExpense(String amount, String category, String date, String note) {
        fillAmount(amount);
        selectCategory(category);
        fillDate(date);
        fillNote(note);
        submitAddForm();
    }

    // -------------------------------------------------------------------------
    // Expense list / table
    // -------------------------------------------------------------------------

    public Locator expenseRows() {
        return page.locator("table tbody tr");
    }

    public Locator emptyState() {
        return page.locator(".empty");
    }

    public int rowCount() {
        return (int) expenseRows().count();
    }

    public boolean listContains(String text) {
        Locator table = page.locator("table");
        if (table.count() == 0) return false;
        return table.textContent().contains(text);
    }

    public List<String> columnValues(int columnIndex) {
        List<String> values = new ArrayList<>();
        Locator rows = expenseRows();
        for (int i = 0; i < rows.count(); i++) {
            values.add(rows.nth(i).locator("td").nth(columnIndex).textContent().trim());
        }
        return values;
    }

    public List<String> dateValues()     { return columnValues(0); }
    public List<String> categoryValues() { return columnValues(1); }
    public List<String> noteValues()     { return columnValues(2); }
    public List<String> amountValues()   { return columnValues(3); }

    // -------------------------------------------------------------------------
    // Total
    // -------------------------------------------------------------------------

    public String totalText() {
        return page.locator(".total-amount").textContent().trim();
    }

    public BigDecimal totalAmount() {
        String raw = totalText().replaceAll("[^0-9.]", "");
        return raw.isEmpty() ? BigDecimal.ZERO : new BigDecimal(raw);
    }

    // -------------------------------------------------------------------------
    // Summaries section (present once summaries UI is added)
    // -------------------------------------------------------------------------

    public Locator monthlySummaryRows() {
        return page.locator(".summary-monthly tr, [data-testid=summary-monthly-row]");
    }

    public Locator categorySummaryRows() {
        return page.locator(".summary-category tr, [data-testid=summary-category-row]");
    }

    public boolean summaryContains(String text) {
        Locator summarySection = page.locator(".summaries, #summaries");
        if (summarySection.count() == 0) return false;
        return summarySection.textContent().contains(text);
    }

    // -------------------------------------------------------------------------
    // Delete
    // -------------------------------------------------------------------------

    public void deleteFirstRow() {
        page.locator("table tbody tr form button[type=submit]").first().click();
    }

    // -------------------------------------------------------------------------
    // Date cells
    // -------------------------------------------------------------------------

    public Locator dateCells() {
        return page.locator("table tbody tr td:first-child");
    }
}
