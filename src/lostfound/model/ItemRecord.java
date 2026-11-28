package lostfound.model;

import java.sql.SQLException;
//import java.time.LocalDateTime;
import java.time.LocalDate;

import lostfound.dao.CampusLocationDAO;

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

    public int getItemId() 
    {
        return item_id;
    }
    public void setItemId(int item_id) 
    {
        this.item_id = item_id;
    }

    public String getItemName() 
    {
        return item_name;
    }
    public void setItemName(String item_name) 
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

    public LocalDate getDateFound() 
    {
        return date_found;
    }
    public void setDateFound(LocalDate date_found) 
    {
        this.date_found = date_found;
    }

    public int getLocationId() 
    {
        return location_id;
    }
    public void setLocationId(int location_id) 
    {
        this.location_id = location_id;
    }

    public int getFoundBy() 
    {
        return found_by;
    }
    public void setFoundBy(int found_by) 
    {
        this.found_by = found_by;
    }

    public ItemStatus getItemStatus() 
    {
        return item_status;
    }
    public void setItemStatus(ItemStatus item_status) 
    {
        this.item_status = item_status;
    }

    public String getLocationLabel() throws SQLException {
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