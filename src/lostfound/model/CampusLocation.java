package lostfound.model;

public class CampusLocation 
{
    private int location_id; // Primary Key
    private String building_name;
    private String specific_area;
    private String location_type;

    public CampusLocation(int location_id, String building_name, String specific_area, String location_type) 
    {
        this.location_id = location_id;
        this.building_name = building_name;
        this.specific_area = specific_area;
        this.location_type = location_type;
    }

    public int getLocation_id() 
    {
        return location_id;
    }

    public String getBuilding_name() 
    {
        return building_name;
    }

    public String getSpecific_area() 
    {
        return specific_area;
    }

    public String getLocation_type() 
    {
        return location_type;
    }
}
