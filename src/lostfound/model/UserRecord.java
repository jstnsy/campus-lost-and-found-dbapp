package lostfound.model;

public class UserRecord {
    private int userId;
    private String idNumber;        // 8-digit DLSU ID; null for visitors
    private String firstName;
    private String lastName;
    private String email;
    private String contactNumber;   // may be null
    private String role;            // Student, Faculty, Visitor, Lost and Found Staff
    private String department;      // may be null (visitors)

    // For a new user: the database assigns the ID
    public UserRecord(String idNumber, String firstName, String lastName, String email,
                      String contactNumber, String role, String department) {
        this(0, idNumber, firstName, lastName, email, contactNumber, role, department);
    }

    // For a user read from the database
    public UserRecord(int userId, String idNumber, String firstName, String lastName, String email,
                      String contactNumber, String role, String department) {
        this.userId = userId;
        this.idNumber = idNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.contactNumber = contactNumber;
        this.role = role;
        this.department = department;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return userId + " | " + idNumber + " | " + firstName + " " + lastName + " | "
                + email + " | " + role + " | " + department;
    }
}