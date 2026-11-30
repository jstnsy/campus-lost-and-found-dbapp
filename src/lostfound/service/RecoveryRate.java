package lostfound.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lostfound.DBConnection;

// Recovery Rate Report: for items found in a given year (by date_found), the number of
// Claimed, Pending, Unclaimed and Disposed items and the recovery rate, per category.
// Recovery rate = items with an Approved claim / total items found * 100.
public class RecoveryRate {

    // One line of the report: a category, or the overall total
    public static class Row {
        private final String label;
        private final int totalFound;
        private final int claimed;
        private final int pending;
        private final int unclaimed;
        private final int disposed;
        private final int approvedItems;

        public Row(String label, int totalFound, int claimed, int pending,
                   int unclaimed, int disposed, int approvedItems) {
            this.label = label;
            this.totalFound = totalFound;
            this.claimed = claimed;
            this.pending = pending;
            this.unclaimed = unclaimed;
            this.disposed = disposed;
            this.approvedItems = approvedItems;
        }

        public String getLabel() { return label; }
        public int getTotalFound() { return totalFound; }
        public int getClaimed() { return claimed; }
        public int getPending() { return pending; }
        public int getUnclaimed() { return unclaimed; }
        public int getDisposed() { return disposed; }
        public int getApprovedItems() { return approvedItems; }

        // Percentage rounded to 2 decimals, or null when nothing was found (0 / 0 is undefined)
        public Double getRecoveryRate() {
            if (totalFound == 0) {
                return null;
            }
            return Math.round(10000.0 * approvedItems / totalFound) / 100.0;
        }
    }

    // The whole report
    public static class Result {
        private final List<Row> byCategory;
        private final Row overall;

        public Result(List<Row> byCategory, Row overall) {
            this.byCategory = byCategory;
            this.overall = overall;
        }

        public List<Row> getByCategory() { return byCategory; }
        public Row getOverall() { return overall; }
    }

    public Result generate(int year) throws SQLException {
        // Categories with no items found that year do not appear.
        // The LEFT JOIN marks each item as recovered or not; DISTINCT stops an item
        // with two Approved claims from being counted twice.
        String sql = "SELECT i.category, COUNT(*) AS total_found, "
                   + "SUM(i.item_status = 'Claimed') AS claimed, "
                   + "SUM(i.item_status = 'Pending') AS pending, "
                   + "SUM(i.item_status = 'Unclaimed') AS unclaimed, "
                   + "SUM(i.item_status = 'Disposed') AS disposed, "
                   + "COUNT(a.item_id) AS approved_items "
                   + "FROM items i "
                   + "LEFT JOIN (SELECT DISTINCT item_id FROM claims WHERE claim_status = 'Approved') a "
                   + "ON a.item_id = i.item_id "
                   + "WHERE YEAR(i.date_found) = ? "
                   + "GROUP BY i.category "
                   + "ORDER BY (COUNT(a.item_id) / COUNT(*)) DESC, CAST(i.category AS CHAR)";

        List<Row> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Row(
                            rs.getString("category"),
                            rs.getInt("total_found"),
                            rs.getInt("claimed"),
                            rs.getInt("pending"),
                            rs.getInt("unclaimed"),
                            rs.getInt("disposed"),
                            rs.getInt("approved_items")));
                }
            }
        }

        // The overall row is the sum of the category rows, so the numbers always agree
        int total = 0, claimed = 0, pending = 0, unclaimed = 0, disposed = 0, approved = 0;
        for (Row r : rows) {
            total += r.getTotalFound();
            claimed += r.getClaimed();
            pending += r.getPending();
            unclaimed += r.getUnclaimed();
            disposed += r.getDisposed();
            approved += r.getApprovedItems();
        }
        return new Result(rows, new Row("Overall", total, claimed, pending, unclaimed, disposed, approved));
    }
}