package lostfound.model;

import java.sql.SQLException;
//import java.time.LocalDateTime;
import java.time.LocalDate;

import lostfound.dao.CampusLocationDAO;
import lostfound.model.CampusLocation;

public class ItemRecord 
{
    private int item_id; // Primary Key
    private String item_name;
    private String description;
    private String category;
    private LocalDate date_found; // Subject to change based on what group agrees for how to store date. // i changed it to localdate instead of localdatetime cause only the date yyyy-mm-dd is used on db 
    private ItemStatus item_status; // values of item_status


    private int location_id; // Foreign key to CampusLocation //idk why u did string as the one schema.sql is int
    private int found_by; // Foreign key to User

    public enum ItemStatus 
    {
        CLAIMED,
        PENDING,
        UNCLAIMED,
        DISPOSED
    }

    public ItemRecord(int item_id, String item_name, String description, String category, LocalDate date_found, ItemStatus item_status, int location_id, int found_by) 
    {
        this.item_id = item_id;
        this.item_name = item_name;
        this.description = description;
        this.category = category;
        this.date_found = date_found;
        this.item_status = item_status;
        this.location_id = location_id;
        this.found_by = found_by;
    }

    public int getItem_id() 
    {
        return item_id;
    }
    public void setItem_id(int item_id) 
    {
        this.item_id = item_id;
    }

    public String getItem_name() 
    {
        return item_name;
    }
    public void setItem_name(String item_name) 
    {
        this.item_name = item_name;
    }

    public String getDescription() 
    {
        return description;
    }
    public void setDescription(String description) 
    {
        this.description = description;
    }

    public String getCategory() 
    {
        return category;
    }
    public void setCategory(String category) 
    {
        this.category = category;
    }

    public LocalDate getDate_found() 
    {
        return date_found;
    }
    public void setDate_found(LocalDate date_found) 
    {
        this.date_found = date_found;
    }

    public int getLocation_id() 
    {
        return location_id;
    }
    public void setLocation_id(int location_id) 
    {
        this.location_id = location_id;
    }

    public int getFound_by() 
    {
        return found_by;
    }
    public void setFound_by(int found_by) 
    {
        this.found_by = found_by;
    }

    public ItemStatus getItem_status() 
    {
        return item_status;
    }
    public void setItem_status(ItemStatus item_status) 
    {
        this.item_status = item_status;
    }

    public String getLocation_buildingandarea() throws SQLException {
        CampusLocation location = new CampusLocationDAO().findById(location_id);

        if (location == null) {
            return "Unknown Location";
        }

        return location.getBuildingName() + " - " + location.getSpecificArea() + " - " + location.getLocationType();
    }

    //copied from userrecord with some changes idk what it does
    @Override
    public String toString() {
        return item_id + " | " + item_name + " | " + description + " | " + category + " | "
                + date_found + " | " + item_status + " | " + location_id + " | " + found_by;
    }

}