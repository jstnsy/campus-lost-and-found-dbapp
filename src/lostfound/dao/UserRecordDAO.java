package lostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import lostfound.DBConnection;
import lostfound.model.UserRecord;

public class UserRecordDAO {

    private static final String COLUMNS =
            "user_id, id_number, first_name, last_name, email, contact_number, role, department";

    public void add(UserRecord u) throws SQLException {
        String sql = "INSERT INTO users (id_number, first_name, last_name, email, contact_number, role, department) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getIdNumber());        // null is stored as NULL (visitors)
            ps.setString(2, u.getFirstName());
            ps.setString(3, u.getLastName());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getContactNumber());
            ps.setString(6, u.getRole());
            ps.setString(7, u.getDepartment());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setUserId(keys.getInt(1));
                }
            }
        }
    }

    public boolean update(UserRecord u) throws SQLException {
        String sql = "UPDATE users SET id_number = ?, first_name = ?, last_name = ?, email = ?, "
                   + "contact_number = ?, role = ?, department = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getIdNumber());
            ps.setString(2, u.getFirstName());
            ps.setString(3, u.getLastName());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getContactNumber());
            ps.setString(6, u.getRole());
            ps.setString(7, u.getDepartment());
            ps.setInt(8, u.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    // MySQL refuses (SQLException) if the user is referenced by items or claims
    public boolean delete(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public UserRecord findById(int userId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? fromRow(rs) : null;
            }
        }
    }

    public List<UserRecord> listAll() throws SQLException {
        return listFiltered(null, null);
    }

    // Pass null for a filter you do not want to apply
    public List<UserRecord> listFiltered(String role, String department) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM users "
                   + "WHERE (? IS NULL OR role = ?) AND (? IS NULL OR department = ?) "
                   + "ORDER BY last_name, first_name";
        List<UserRecord> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            ps.setString(2, role);
            ps.setString(3, department);
            ps.setString(4, department);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(fromRow(rs));
                }
            }
        }
        return result;
    }

    private UserRecord fromRow(ResultSet rs) throws SQLException {
        return new UserRecord(
                rs.getInt("user_id"),
                rs.getString("id_number"),        // null for visitors
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("contact_number"),
                rs.getString("role"),
                rs.getString("department"));
    }
}