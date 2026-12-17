package com.expensetracker.support;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TestDataSeeder {

    private final String jdbcUrl;

    public TestDataSeeder(Path dbPath) {
        this.jdbcUrl = "jdbc:sqlite:" + dbPath.toAbsolutePath();
    }

    public void reset() {
        try (Connection conn = DriverManager.getConnection(jdbcUrl)) {
            conn.createStatement().execute("DELETE FROM expenses");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to reset expenses table", e);
        }
    }

    /**
     * Full baseline dataset spanning three months, three categories, and
     * varied notes — used by filter, search, and summary tests.
     *
     * Month    | Category      | Amount  | Note
     * ---------|---------------|---------|-------------------
     * Jan-2026 | Food          |  12.50  | coffee beans
     * Jan-2026 | Transport     |  30.00  | metro card
     * Feb-2026 | Food          |  45.25  | Groceries at Market
     * Feb-2026 | Utilities     |  60.00  | electric bill
     * Mar-2026 | Entertainment |  18.00  | movie night
     * Mar-2026 | Food          |  40.00  | dinner
     */
    public void seedBaseline() {
        insert(12.50, "Food",          "2026-01-01", "coffee beans");
        insert(30.00, "Transport",     "2026-01-15", "metro card");
        insert(45.25, "Food",          "2026-02-01", "Groceries at Market");
        insert(60.00, "Utilities",     "2026-02-20", "electric bill");
        insert(18.00, "Entertainment", "2026-03-05", "movie night");
        insert(40.00, "Food",          "2026-03-31", "dinner");
    }

    /**
     * Minimal two-row dataset for boundary date tests.
     */
    public void seedBoundaryDates() {
        insert(10.00, "Food",      "2026-02-01", "first of month");
        insert(20.00, "Transport", "2026-02-28", "last of feb");
        insert(30.00, "Food",      "2026-03-01", "first of march");
    }

    /**
     * Dataset with expenses that have empty notes to validate search exclusion.
     */
    public void seedWithEmptyNotes() {
        insert(5.00,  "Food",      "2026-01-10", "");
        insert(15.00, "Transport", "2026-01-20", "taxi");
        insert(25.00, "Utilities", "2026-01-25", "");
    }

    public void insert(double amount, String category, String date, String note) {
        String sql = "INSERT INTO expenses (amount, category, expense_date, note) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, amount);
            stmt.setString(2, category);
            stmt.setString(3, date);
            stmt.setString(4, note);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert expense", e);
        }
    }
}
