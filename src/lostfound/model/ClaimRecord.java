package lostfound.model;

import java.time.LocalDate;

public class ClaimRecord {
    private int claimId;
    private int itemId;
    private int claimantId;
    private LocalDate claimDate;
    private String claimStatus;        // Pending, Approved, Rejected
    private String claimReason;
    private Integer processedBy;       // null while Pending
    private LocalDate processedDate;   // null while Pending

    // For a new claim: always starts Pending and unprocessed; the database assigns the ID
    public ClaimRecord(int itemId, int claimantId, LocalDate claimDate, String claimReason) {
        this(0, itemId, claimantId, claimDate, "Pending", claimReason, null, null);
    }

    // For a claim read from the database
    public ClaimRecord(int claimId, int itemId, int claimantId, LocalDate claimDate,
                       String claimStatus, String claimReason,
                       Integer processedBy, LocalDate processedDate) {
        this.claimId = claimId;
        this.itemId = itemId;
        this.claimantId = claimantId;
        this.claimDate = claimDate;
        this.claimStatus = claimStatus;
        this.claimReason = claimReason;
        this.processedBy = processedBy;
        this.processedDate = processedDate;
    }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getClaimantId() { return claimantId; }
    public void setClaimantId(int claimantId) { this.claimantId = claimantId; }

    public LocalDate getClaimDate() { return claimDate; }
    public void setClaimDate(LocalDate claimDate) { this.claimDate = claimDate; }

    public String getClaimStatus() { return claimStatus; }
    public void setClaimStatus(String claimStatus) { this.claimStatus = claimStatus; }

    public String getClaimReason() { return claimReason; }
    public void setClaimReason(String claimReason) { this.claimReason = claimReason; }

    public Integer getProcessedBy() { return processedBy; }
    public void setProcessedBy(Integer processedBy) { this.processedBy = processedBy; }

    public LocalDate getProcessedDate() { return processedDate; }
    public void setProcessedDate(LocalDate processedDate) { this.processedDate = processedDate; }

    @Override
    public String toString() {
        return claimId + " | item " + itemId + " | claimant " + claimantId + " | filed " + claimDate
                + " | " + claimStatus + " | by " + processedBy + " on " + processedDate;
    }
}