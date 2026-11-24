package lostfound.model;

import java.time.LocalDateTime;

public class ItemRecord 
{
    private int item_id; // Primary Key
    private String item_name;
    private String description;
    private String category;
    private LocalDateTime date_found; // Subject to change based on what group agrees for how to store date.
    private ItemStatus item_status; // values of item_status


    private String location_id; // Foreign key to CampusLocation
    private int found_by; // Foreign key to User

    public enum ItemStatus 
    {
        CLAIMED,
        PENDING,
        UNCLAIMED,
        DISPOSED
    }

    public ItemRecord(int item_id, String item_name, String description, String category, LocalDateTime date_found, ItemStatus item_status, String location_id, int found_by) 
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

    public String getItem_name() 
    {
        return item_name;
    }

    public String getDescription() 
    {
        return description;
    }

    public String getCategory() 
    {
        return category;
    }

    public LocalDateTime getDate_found() 
    {
        return date_found;
    }

    public String getLocation_id() 
    {
        return location_id;
    }

    public int getFound_by() 
    {
        return found_by;
    }

    public ItemStatus getItem_status() 
    {
        return item_status;
    }

}