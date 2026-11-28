package lostfound.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import lostfound.DBConnection;
import lostfound.model.ClaimRecord;

public class ClaimRecordDAO {

    private static final String COLUMNS =
            "claim_id, item_id, claimant_id, claim_date, claim_status, claim_reason, processed_by, processed_date";

    // ---------- add ----------
    public void add(ClaimRecord c) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            add(conn, c);
        }
    }

    // Uses a connection the caller controls (for transactions)
    public void add(Connection conn, ClaimRecord c) throws SQLException {
        String sql = "INSERT INTO claims (item_id, claimant_id, claim_date, claim_status, claim_reason, "
                   + "processed_by, processed_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, c);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setClaimId(keys.getInt(1));
                }
            }
        }
    }

    // ---------- update ----------
    public boolean update(ClaimRecord c) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return update(conn, c);
        }
    }

    public boolean update(Connection conn, ClaimRecord c) throws SQLException {
        String sql = "UPDATE claims SET item_id = ?, claimant_id = ?, claim_date = ?, claim_status = ?, "
                   + "claim_reason = ?, processed_by = ?, processed_date = ? WHERE claim_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, c);
            ps.setInt(8, c.getClaimId());
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- delete ----------
    public boolean delete(int claimId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return delete(conn, claimId);
        }
    }

    public boolean delete(Connection conn, int claimId) throws SQLException {
        String sql = "DELETE FROM claims WHERE claim_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- view one ----------
    public ClaimRecord findById(int claimId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findById(conn, claimId);
        }
    }

    public ClaimRecord findById(Connection conn, int claimId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM claims WHERE claim_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? fromRow(rs) : null;
            }
        }
    }

    // ---------- list ----------
    public List<ClaimRecord> listAll() throws SQLException {
        return listFiltered(null, null, null);
    }

    // Filters from the proposal: claim status, or claim date (year and month).
    // Pass null for any filter you do not want to apply.
    public List<ClaimRecord> listFiltered(String status, Integer year, Integer month) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM claims "
                   + "WHERE (? IS NULL OR claim_status = ?) "
                   + "AND (? IS NULL OR YEAR(claim_date) = ?) "
                   + "AND (? IS NULL OR MONTH(claim_date) = ?) "
                   + "ORDER BY claim_date DESC, claim_id";
        List<ClaimRecord> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, status);
            ps.setObject(3, year, Types.INTEGER);
            ps.setObject(4, year, Types.INTEGER);
            ps.setObject(5, month, Types.INTEGER);
            ps.setObject(6, month, Types.INTEGER);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(fromRow(rs));
                }
            }
        }
        return result;
    }

    // How many claims an item has with a given status (used by the claim rules)
    public int countForItem(Connection conn, int itemId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM claims WHERE item_id = ? AND claim_status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // True if this claimant already has a claim with this status on the item
    public boolean hasClaim(Connection conn, int itemId, int claimantId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM claims WHERE item_id = ? AND claimant_id = ? AND claim_status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, claimantId);
            ps.setString(3, status);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // All claims on an item with a given status
    public List<ClaimRecord> listByItemAndStatus(Connection conn, int itemId, String status) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM claims WHERE item_id = ? AND claim_status = ? ORDER BY claim_id";
        List<ClaimRecord> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(fromRow(rs));
                }
            }
        }
        return result;
    }

    // ---------- helpers ----------
    // Sets parameters 1 to 7, in the same order in the INSERT and the UPDATE
    private void bind(PreparedStatement ps, ClaimRecord c) throws SQLException {
        ps.setInt(1, c.getItemId());
        ps.setInt(2, c.getClaimantId());
        ps.setDate(3, Date.valueOf(c.getClaimDate()));
        ps.setString(4, c.getClaimStatus());
        ps.setString(5, c.getClaimReason());
        ps.setObject(6, c.getProcessedBy(), Types.INTEGER);          // null becomes NULL
        ps.setDate(7, c.getProcessedDate() == null ? null : Date.valueOf(c.getProcessedDate()));
    }

    private ClaimRecord fromRow(ResultSet rs) throws SQLException {
        int pb = rs.getInt("processed_by");
        Integer processedBy = rs.wasNull() ? null : pb;
        Date pd = rs.getDate("processed_date");
        return new ClaimRecord(
                rs.getInt("claim_id"),
                rs.getInt("item_id"),
                rs.getInt("claimant_id"),
                rs.getDate("claim_date").toLocalDate(),
                rs.getString("claim_status"),
                rs.getString("claim_reason"),
                processedBy,
                pd == null ? null : pd.toLocalDate());
    }
}