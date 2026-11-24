package lostfound.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lostfound.Constants;
import lostfound.DBConnection;

// Staff Activity Report: claims processed per Lost and Found Staff member
// for a given year and month, counted by processed_date (not claim_date).
public class StaffActivity {

    // One line of the report
    public static class Row {
        private final int staffId;
        private final String staffName;
        private final int approved;
        private final int rejected;
        private final int totalProcessed;

        public Row(int staffId, String staffName, int approved, int rejected, int totalProcessed) {
            this.staffId = staffId;
            this.staffName = staffName;
            this.approved = approved;
            this.rejected = rejected;
            this.totalProcessed = totalProcessed;
        }

        public int getStaffId() { return staffId; }
        public String getStaffName() { return staffName; }
        public int getApproved() { return approved; }
        public int getRejected() { return rejected; }
        public int getTotalProcessed() { return totalProcessed; }

        @Override
        public String toString() {
            return String.format("%-15s | Approved %d | Rejected %d | Total %d",
                    staffName, approved, rejected, totalProcessed);
        }
    }

    public List<Row> generate(int year, int month) throws SQLException {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        // The year and month conditions are in the ON clause so staff with no
        // processed claims still appear with zeros.
        String sql = "SELECT u.user_id, CONCAT(u.first_name, ' ', u.last_name) AS staff_name, "
                   + "COALESCE(SUM(c.claim_status = ?), 0) AS approved, "
                   + "COALESCE(SUM(c.claim_status = ?), 0) AS rejected, "
                   + "COUNT(c.claim_id) AS total_processed "
                   + "FROM users u "
                   + "LEFT JOIN claims c ON c.processed_by = u.user_id "
                   + "AND YEAR(c.processed_date) = ? AND MONTH(c.processed_date) = ? "
                   + "WHERE u.role = ? "
                   + "GROUP BY u.user_id, u.first_name, u.last_name "
                   + "ORDER BY total_processed DESC, u.last_name";

        List<Row> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Constants.CLAIM_APPROVED);
            ps.setString(2, Constants.CLAIM_REJECTED);
            ps.setInt(3, year);
            ps.setInt(4, month);
            ps.setString(5, Constants.ROLE_STAFF);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Row(
                            rs.getInt("user_id"),
                            rs.getString("staff_name"),
                            rs.getInt("approved"),
                            rs.getInt("rejected"),
                            rs.getInt("total_processed")));
                }
            }
        }
        return rows;
    }
}