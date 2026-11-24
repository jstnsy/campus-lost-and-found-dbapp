package lostfound.model;

public class UserRecord 
{
    private int user_id; // Primary Key
    private String first_name;
    private String last_name;
    private String email;
    private String contact_number;
    private Role role;
    private String department;

    public enum Role 
    {
        STUDENT,
        FACULTY,
        VISITOR,
        LFSTAFF // lost and found staffs
    }

    public UserRecord(int user_id, String first_name, String last_name, String email, String contact_number, Role role, String department) 
    {
        this.user_id = user_id;
        this.first_name = first_name;
        this.last_name = last_name;
        this.email = email;
        this.contact_number = contact_number;
        this.role = role;
        this.department = department;
    }

    public int getUser_id() 
    {
        return user_id;
    }

    public String getFirst_name() 
    {
        return first_name;
    }

    public String getLast_name() 
    {
        return last_name;
    }

    public String getEmail() 
    {
        return email;
    }

    public String getContact_number() 
    {
        return contact_number;
    }

    public Role getRole() 
    {
        return role;
    }

    public String getDepartment() 
    {
        return department;
    }

}
