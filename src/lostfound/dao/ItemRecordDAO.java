package lostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

import lostfound.DBConnection;
import lostfound.model.ItemRecord;

public class ItemRecordDAO {
    private static final String COLUMNS =
            "item_id, item_name, description, category, location_id, date_found, found_by, item_status";
    
    public void add(ItemRecord i) throws SQLException {
        String sql = "INSERT INTO items (item_name, description, category, location_id, date_found, found_by, item_status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, i.getItemName());        
            ps.setString(2, i.getDescription());
            ps.setString(3, i.getCategory());
            ps.setInt(4, i.getLocationId()); //foreign key
            ps.setDate(5, Date.valueOf(i.getDateFound())); //date
            ps.setInt(6, i.getFoundBy());
            ps.setString(7, statusToDb(i.getItemStatus())); //enum
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    i.setItemId(keys.getInt(1));
                }
            }
        }
    }

    public boolean update(ItemRecord i) throws SQLException {
        String sql = "UPDATE items SET item_name = ?, description = ?, category = ?, location_id = ?, "
                + "date_found = ?, found_by = ?, item_status = ? WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, i.getItemName());
            ps.setString(2, i.getDescription());
            ps.setString(3, i.getCategory());
            ps.setInt(4, i.getLocationId());
            ps.setDate(5, Date.valueOf(i.getDateFound()));
            ps.setInt(6, i.getFoundBy());
            ps.setString(7, statusToDb(i.getItemStatus()));
            ps.setInt(8, i.getItemId());
            return ps.executeUpdate() > 0;
        }
    }

        // MySQL refuses (SQLException) if the  item is referenced by   claims
    public boolean delete(int item_id) throws SQLException {
        String sql = "DELETE FROM items WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item_id);
            return ps.executeUpdate() > 0;
        }
    }

    public ItemRecord findById(int item_id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM items WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item_id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? fromRow(rs) : null;
            }
        }
    }

/*  idk theres no null ig?
    public List<ItemRecord> listAll() throws SQLException {
        return listFiltered(null, null);
    }

    
    public List<ItemRecord> listFiltered() throws SQLException {
    } 

    
*/
    //filter for claimed or unclaimed
    public List<ItemRecord> listByStatus(ItemRecord.ItemStatus status) throws SQLException {
    String sql = "SELECT " + COLUMNS + " FROM items WHERE item_status = ?";

    List<ItemRecord> result = new ArrayList<>();

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, statusToDb(status));

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(fromRow(rs));
            }
        }
    }

    return result;
    }


    public List<ItemRecord> listAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM items ORDER BY item_id";

        List<ItemRecord> result = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(fromRow(rs));
            }
        }

        return result;
    }

    private ItemRecord fromRow(ResultSet rs) throws SQLException {
        return new ItemRecord(
            rs.getInt("item_id"),
            rs.getString("item_name"),
            rs.getString("description"),
            rs.getString("category"),
            rs.getDate("date_found").toLocalDate(),
            ItemRecord.ItemStatus.valueOf(rs.getString("item_status").toUpperCase()),
            rs.getInt("location_id"),
            rs.getInt("found_by")
        );
    }

    //this is for converting the all upercase enums to lowercase except first letter
    private String statusToDb(ItemRecord.ItemStatus status) {
        String name = status.name().toLowerCase();
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    // Pass null for any filter you do not want to apply
    public List<ItemRecord> listFiltered(ItemRecord.ItemStatus status, String category,
                                         Integer year, Integer month) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM items "
                   + "WHERE (? IS NULL OR item_status = ?) "
                   + "AND (? IS NULL OR category = ?) "
                   + "AND (? IS NULL OR YEAR(date_found) = ?) "
                   + "AND (? IS NULL OR MONTH(date_found) = ?) "
                   + "ORDER BY date_found DESC, item_id";
        String statusText = (status == null) ? null : statusToDb(status);
        List<ItemRecord> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusText);
            ps.setString(2, statusText);
            ps.setString(3, category);
            ps.setString(4, category);
            ps.setObject(5, year, java.sql.Types.INTEGER);
            ps.setObject(6, year, java.sql.Types.INTEGER);
            ps.setObject(7, month, java.sql.Types.INTEGER);
            ps.setObject(8, month, java.sql.Types.INTEGER);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(fromRow(rs));
                }
            }
        }
        return result;
    }

    // Reads an item using a connection the caller controls (for transactions)
    public ItemRecord findById(java.sql.Connection conn, int itemId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM items WHERE item_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? fromRow(rs) : null;
            }
        }
    }

    // Changes only the status of an item, using the caller's connection
    public void updateStatus(java.sql.Connection conn, int itemId, ItemRecord.ItemStatus status) throws SQLException {
        String sql = "UPDATE items SET item_status = ? WHERE item_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusToDb(status));
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }
}