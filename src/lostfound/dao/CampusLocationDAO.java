package lostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import lostfound.DBConnection;
import lostfound.model.CampusLocation;

public class CampusLocationDAO {

    // Adds a new location and stores the generated ID back into the object
    public void add(CampusLocation loc) throws SQLException {
        String sql = "INSERT INTO campus_locations (building_name, specific_area, location_type) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, loc.getBuildingName());
            ps.setString(2, loc.getSpecificArea());
            ps.setString(3, loc.getLocationType());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    loc.setLocationId(keys.getInt(1));
                }
            }
        }
    }

    // Returns true if a row was updated
    public boolean update(CampusLocation loc) throws SQLException {
        String sql = "UPDATE campus_locations SET building_name = ?, specific_area = ?, location_type = ? WHERE location_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loc.getBuildingName());
            ps.setString(2, loc.getSpecificArea());
            ps.setString(3, loc.getLocationType());
            ps.setInt(4, loc.getLocationId());
            return ps.executeUpdate() > 0;
        }
    }

    // Returns true if a row was deleted. MySQL refuses (SQLException) if items still use this location.
    public boolean delete(int locationId) throws SQLException {
        String sql = "DELETE FROM campus_locations WHERE location_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, locationId);
            return ps.executeUpdate() > 0;
        }
    }

    // View one location; returns null if the ID does not exist
    public CampusLocation findById(int locationId) throws SQLException {
        String sql = "SELECT location_id, building_name, specific_area, location_type "
                   + "FROM campus_locations WHERE location_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, locationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? fromRow(rs) : null;
            }
        }
    }

    // List all locations
    public List<CampusLocation> listAll() throws SQLException {
        return listFiltered(null, null);
    }

    // List with optional filters: pass null for a filter you do not want to apply
    public List<CampusLocation> listFiltered(String locationType, String buildingName) throws SQLException {
        String sql = "SELECT location_id, building_name, specific_area, location_type "
                   + "FROM campus_locations "
                   + "WHERE (? IS NULL OR location_type = ?) AND (? IS NULL OR building_name = ?) "
                   + "ORDER BY building_name, specific_area";
        List<CampusLocation> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, locationType);
            ps.setString(2, locationType);
            ps.setString(3, buildingName);
            ps.setString(4, buildingName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(fromRow(rs));
                }
            }
        }
        return result;
    }

    // Turns the current row of a ResultSet into a CampusLocation object
    private CampusLocation fromRow(ResultSet rs) throws SQLException {
        return new CampusLocation(
                rs.getInt("location_id"),
                rs.getString("building_name"),
                rs.getString("specific_area"),
                rs.getString("location_type"));
    }
}