package lostfound.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import lostfound.DBConnection;

// Claims Report: claims filed in a given year and month (by claim_date, not processed_date),
// with counts per claim status and per claimant role. Each claim is counted once.
public class Claims {

    // The whole report: one set of counts
    public static class Result {
        private final int total;
        private final int pending;
        private final int approved;
        private final int rejected;
        private final int students;
        private final int faculty;
        private final int visitors;

        public Result(int total, int pending, int approved, int rejected,
                      int students, int faculty, int visitors) {
            this.total = total;
            this.pending = pending;
            this.approved = approved;
            this.rejected = rejected;
            this.students = students;
            this.faculty = faculty;
            this.visitors = visitors;
        }

        public int getTotal() { return total; }
        public int getPending() { return pending; }
        public int getApproved() { return approved; }
        public int getRejected() { return rejected; }
        public int getStudents() { return students; }
        public int getFaculty() { return faculty; }
        public int getVisitors() { return visitors; }
    }

    public Result generate(int year, int month) throws SQLException {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        // One row of counts. With no matching claims the sums are NULL, so COALESCE gives 0.
        String sql = "SELECT COUNT(*) AS total_claims, "
                   + "COALESCE(SUM(c.claim_status = 'Pending'), 0) AS pending, "
                   + "COALESCE(SUM(c.claim_status = 'Approved'), 0) AS approved, "
                   + "COALESCE(SUM(c.claim_status = 'Rejected'), 0) AS rejected, "
                   + "COALESCE(SUM(u.role = 'Student'), 0) AS students, "
                   + "COALESCE(SUM(u.role = 'Faculty'), 0) AS faculty, "
                   + "COALESCE(SUM(u.role = 'Visitor'), 0) AS visitors "
                   + "FROM claims c JOIN users u ON u.user_id = c.claimant_id "
                   + "WHERE YEAR(c.claim_date) = ? AND MONTH(c.claim_date) = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();   // an aggregate query without GROUP BY always returns one row
                return new Result(
                        rs.getInt("total_claims"),
                        rs.getInt("pending"),
                        rs.getInt("approved"),
                        rs.getInt("rejected"),
                        rs.getInt("students"),
                        rs.getInt("faculty"),
                        rs.getInt("visitors"));
            }
        }
    }
}