package lostfound.model;

public class UserRecord {
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private String contactNumber;   // may be null
    private String role;            // Student, Faculty, Visitor, Lost and Found Staff
    private String department;      // may be null (visitors)

    // For a new user: the database assigns the ID
    public UserRecord(String firstName, String lastName, String email,
                      String contactNumber, String role, String department) {
        this(0, firstName, lastName, email, contactNumber, role, department);
    }

    // For a user read from the database
    public UserRecord(int userId, String firstName, String lastName, String email,
                      String contactNumber, String role, String department) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.contactNumber = contactNumber;
        this.role = role;
        this.department = department;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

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
        return userId + " | " + firstName + " " + lastName + " | " + email + " | "
                + role + " | " + department;
    }
}