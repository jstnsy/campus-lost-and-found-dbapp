package lostfound.model;

public class CampusLocation {
    private int locationId;
    private String buildingName;
    private String specificArea;
    private String locationType;

    // For a new location: the database assigns the ID
    public CampusLocation(String buildingName, String specificArea, String locationType) {
        this(0, buildingName, specificArea, locationType);
    }

    // For a location read from the database
    public CampusLocation(int locationId, String buildingName, String specificArea, String locationType) {
        this.locationId = locationId;
        this.buildingName = buildingName;
        this.specificArea = specificArea;
        this.locationType = locationType;
    }

    public int getLocationId() { return locationId; }
    public void setLocationId(int locationId) { this.locationId = locationId; }

    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }

    public String getSpecificArea() { return specificArea; }
    public void setSpecificArea(String specificArea) { this.specificArea = specificArea; }

    public String getLocationType() { return locationType; }
    public void setLocationType(String locationType) { this.locationType = locationType; }

    @Override
    public String toString() {
        return locationId + " | " + buildingName + " | " + specificArea + " | " + locationType;
    }
}