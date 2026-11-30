package lostfound.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lostfound.DBConnection;

// Found Items Report: items found in a given year and month (by date_found),
// with the total, a breakdown by category, and a breakdown by campus building.
public class FoundItems {

    // One line of a breakdown, such as "Electronics: 3"
    public static class CountRow {
        private final String label;
        private final int count;

        public CountRow(String label, int count) {
            this.label = label;
            this.count = count;
        }

        public String getLabel() { return label; }
        public int getCount() { return count; }
    }

    // The whole report
    public static class Result {
        private final int total;
        private final List<CountRow> byCategory;
        private final List<CountRow> byBuilding;

        public Result(int total, List<CountRow> byCategory, List<CountRow> byBuilding) {
            this.total = total;
            this.byCategory = byCategory;
            this.byBuilding = byBuilding;
        }

        public int getTotal() { return total; }
        public List<CountRow> getByCategory() { return byCategory; }
        public List<CountRow> getByBuilding() { return byBuilding; }
    }

    public Result generate(int year, int month) throws SQLException {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        String categorySql = "SELECT category, COUNT(*) AS found FROM items "
                + "WHERE YEAR(date_found) = ? AND MONTH(date_found) = ? "
                + "GROUP BY category ORDER BY found DESC, category";

        String buildingSql = "SELECT l.building_name, COUNT(*) AS found "
                + "FROM items i JOIN campus_locations l ON l.location_id = i.location_id "
                + "WHERE YEAR(i.date_found) = ? AND MONTH(i.date_found) = ? "
                + "GROUP BY l.building_name ORDER BY found DESC, l.building_name";

        try (Connection conn = DBConnection.getConnection()) {
            List<CountRow> byCategory = countRows(conn, categorySql, year, month);
            List<CountRow> byBuilding = countRows(conn, buildingSql, year, month);

            // Every item has exactly one category, so the rows add up to the total
            int total = 0;
            for (CountRow r : byCategory) {
                total += r.getCount();
            }
            return new Result(total, byCategory, byBuilding);
        }
    }

    // Runs a query that returns (label, count) rows
    private List<CountRow> countRows(Connection conn, String sql, int year, int month) throws SQLException {
        List<CountRow> rows = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new CountRow(rs.getString(1), rs.getInt(2)));
                }
            }
        }
        return rows;
    }
}