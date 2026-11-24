package lostfound.model;

import java.time.LocalDateTime;

public class ClaimRecord 
{
    private int claim_id; // Primary Key
    private LocalDateTime processed_date; // Subject to change based on what group agrees for how to store date.
    private LocalDateTime claim_date; // Subject to change based on what group agrees for how to store date.
    private String claim_status;
    private String claim_reason;

    private int item_id; // Foreign key to Item
    private int user_id; // Foreign key to User

    public ClaimRecord(int claim_id, LocalDateTime processed_date, LocalDateTime claim_date, String claim_status, String claim_reason, int item_id, int user_id) 
    {
        this.claim_id = claim_id;
        this.processed_date = processed_date;
        this.claim_date = claim_date;
        this.claim_status = claim_status;
        this.claim_reason = claim_reason;
        this.item_id = item_id;
        this.user_id = user_id;
    }

    public int getClaim_id() 
    {
        return claim_id;
    }

    public LocalDateTime getProcessed_date() 
    {
        return processed_date;
    }

    public LocalDateTime getClaim_date() 
    {
        return claim_date;
    }

    public String getClaim_status() 
    {
        return claim_status;
    }

    public String getClaim_reason() 
    {
        return claim_reason;
    }

    public int getItem_id() 
    {
        return item_id;
    }

    public int getUser_id() 
    {
        return user_id;
    }
}
