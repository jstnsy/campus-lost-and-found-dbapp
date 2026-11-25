package lostfound;

import java.util.List;

// Allowed values for every restricted column.
// These must match the ENUM lists in database/schema/schema.sql exactly.
// If a list changes in the schema, change it here too.
public final class Constants {

    private Constants() { }   // prevents creating objects; this class only holds values

    // ---- users.role ----
    public static final String ROLE_STUDENT = "Student";
    public static final String ROLE_FACULTY = "Faculty";
    public static final String ROLE_VISITOR = "Visitor";
    public static final String ROLE_STAFF   = "Lost and Found Staff";

    public static final List<String> ROLES =
            List.of(ROLE_STUDENT, ROLE_FACULTY, ROLE_VISITOR, ROLE_STAFF);

    // Roles allowed to file a claim (staff process claims, they do not file them)
    public static final List<String> CLAIMANT_ROLES =
            List.of(ROLE_STUDENT, ROLE_FACULTY, ROLE_VISITOR);

    // ---- users.department ----
    public static final List<String> DEPARTMENTS =
            List.of("BAGCED", "CCS", "CLA", "COS", "GCOE", "RVRCOB", "SOE", "TDSOL", "SHS",
                    "Administrative Office", "Other");

    // ---- items.category ----
    public static final List<String> ITEM_CATEGORIES =
            List.of("Electronics", "Bags", "Clothing", "IDs and Cards", "Wallets", "Keys",
                    "Books and Stationery", "Water Bottles", "Accessories", "Other");

    // ---- items.item_status ----
    public static final String ITEM_UNCLAIMED = "Unclaimed";
    public static final String ITEM_PENDING   = "Pending";
    public static final String ITEM_CLAIMED   = "Claimed";
    public static final String ITEM_DISPOSED  = "Disposed";

    public static final List<String> ITEM_STATUSES =
            List.of(ITEM_UNCLAIMED, ITEM_PENDING, ITEM_CLAIMED, ITEM_DISPOSED);

    // ---- claims.claim_status ----
    public static final String CLAIM_PENDING  = "Pending";
    public static final String CLAIM_APPROVED = "Approved";
    public static final String CLAIM_REJECTED = "Rejected";

    public static final List<String> CLAIM_STATUSES =
            List.of(CLAIM_PENDING, CLAIM_APPROVED, CLAIM_REJECTED);

    // ---- campus_locations.location_type ----
    public static final List<String> LOCATION_TYPES =
            List.of("Classroom", "Laboratory", "Library", "Cafeteria", "Office",
                    "Gym and Sports Facility", "Hallway and Lobby", "Restroom",
                    "Outdoor Grounds", "Other");
}