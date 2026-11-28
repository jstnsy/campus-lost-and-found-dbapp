package lostfound.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import lostfound.Constants;
import lostfound.DBConnection;
import lostfound.dao.ClaimRecordDAO;
import lostfound.dao.ItemRecordDAO;
import lostfound.dao.UserRecordDAO;
import lostfound.model.ClaimRecord;
import lostfound.model.ItemRecord;
import lostfound.model.ItemRecord.ItemStatus;
import lostfound.model.UserRecord;

// The rules of the claim process. Every change to a claim also keeps the
// item's status in step, inside one all-or-nothing transaction.
public class ClaimService {

    private final ClaimRecordDAO claimDao = new ClaimRecordDAO();
    private final ItemRecordDAO itemDao = new ItemRecordDAO();
    private final UserRecordDAO userDao = new UserRecordDAO();

    // A block of database work that runs inside one transaction
    private interface Work {
        void run(Connection conn) throws SQLException, BusinessRuleException;
    }

    // Files a new claim (status Pending) and marks the item Pending.
    public ClaimRecord fileClaim(int itemId, int claimantId, String reason)
            throws SQLException, BusinessRuleException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new BusinessRuleException("A reason for the claim is required.");
        }
        UserRecord claimant = userDao.findById(claimantId);
        if (claimant == null) {
            throw new BusinessRuleException("The claimant does not exist.");
        }
        if (!Constants.CLAIMANT_ROLES.contains(claimant.getRole())) {
            throw new BusinessRuleException("Lost and Found Staff cannot file claims.");
        }

        ClaimRecord claim = new ClaimRecord(itemId, claimantId, LocalDate.now(), reason.trim());
        inTransaction(conn -> {
            ItemRecord item = itemDao.findById(conn, itemId);
            if (item == null) {
                throw new BusinessRuleException("That item does not exist.");
            }
            if (item.getItemStatus() == ItemStatus.DISPOSED) {
                throw new BusinessRuleException("This item has been disposed of and cannot be claimed.");
            }
            if (item.getItemStatus() == ItemStatus.CLAIMED) {
                throw new BusinessRuleException("This item has already been claimed.");
            }
            if (claimDao.hasClaim(conn, itemId, claimantId, Constants.CLAIM_PENDING)) {
                throw new BusinessRuleException("This user already has a pending claim for this item.");
            }
            claimDao.add(conn, claim);
            syncItemStatus(conn, itemId);
        });
        return claim;
    }

    // Approves a pending claim. The item becomes Claimed and its other pending claims are rejected.
    public void approve(int claimId, int staffId) throws SQLException, BusinessRuleException {
        decide(claimId, staffId, true);
    }

    // Rejects a pending claim. If no claims remain open, the item goes back to Unclaimed.
    public void reject(int claimId, int staffId) throws SQLException, BusinessRuleException {
        decide(claimId, staffId, false);
    }

    // Deletes a claim and re-syncs the item's status.
    public void deleteClaim(int claimId) throws SQLException, BusinessRuleException {
        inTransaction(conn -> {
            ClaimRecord claim = claimDao.findById(conn, claimId);
            if (claim == null) {
                throw new BusinessRuleException("That claim no longer exists.");
            }
            claimDao.delete(conn, claimId);
            syncItemStatus(conn, claim.getItemId());
        });
    }

    // Changes the reason of a pending claim. Its status is not touched.
    public void updateReason(int claimId, String reason) throws SQLException, BusinessRuleException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new BusinessRuleException("A reason for the claim is required.");
        }
        inTransaction(conn -> {
            ClaimRecord claim = claimDao.findById(conn, claimId);
            if (claim == null) {
                throw new BusinessRuleException("That claim no longer exists.");
            }
            if (!Constants.CLAIM_PENDING.equals(claim.getClaimStatus())) {
                throw new BusinessRuleException("Only a pending claim can be edited.");
            }
            claim.setClaimReason(reason.trim());
            claimDao.update(conn, claim);
        });
    }

    // ---------- internals ----------

    private void decide(int claimId, int staffId, boolean approve)
            throws SQLException, BusinessRuleException {
        UserRecord staff = userDao.findById(staffId);
        if (staff == null || !Constants.ROLE_STAFF.equals(staff.getRole())) {
            throw new BusinessRuleException("Only a Lost and Found Staff member can process claims.");
        }

        inTransaction(conn -> {
            ClaimRecord claim = claimDao.findById(conn, claimId);
            if (claim == null) {
                throw new BusinessRuleException("That claim does not exist.");
            }
            if (!Constants.CLAIM_PENDING.equals(claim.getClaimStatus())) {
                throw new BusinessRuleException("Only a pending claim can be "
                        + (approve ? "approved" : "rejected") + ". This claim is already "
                        + claim.getClaimStatus().toLowerCase() + ".");
            }
            int itemId = claim.getItemId();

            if (approve) {
                ItemRecord item = itemDao.findById(conn, itemId);
                if (item.getItemStatus() == ItemStatus.DISPOSED) {
                    throw new BusinessRuleException("This item has been disposed of, so its claims cannot be approved.");
                }
                if (claimDao.countForItem(conn, itemId, Constants.CLAIM_APPROVED) > 0) {
                    throw new BusinessRuleException("This item already has an approved claim.");
                }
                // Only one claim can win: reject the other pending claims on this item
                for (ClaimRecord other : claimDao.listByItemAndStatus(conn, itemId, Constants.CLAIM_PENDING)) {
                    if (other.getClaimId() != claimId) {
                        markDecided(other, Constants.CLAIM_REJECTED, staffId);
                        claimDao.update(conn, other);
                    }
                }
            }

            markDecided(claim, approve ? Constants.CLAIM_APPROVED : Constants.CLAIM_REJECTED, staffId);
            claimDao.update(conn, claim);
            syncItemStatus(conn, itemId);
        });
    }

    // Records who decided and when. The date is never earlier than the claim date,
    // which the schema's CHECK rule requires.
    private void markDecided(ClaimRecord claim, String status, int staffId) {
        LocalDate today = LocalDate.now();
        claim.setClaimStatus(status);
        claim.setProcessedBy(staffId);
        claim.setProcessedDate(today.isBefore(claim.getClaimDate()) ? claim.getClaimDate() : today);
    }

    // Recalculates an item's status from its claims. Disposed items are left alone.
    private void syncItemStatus(Connection conn, int itemId) throws SQLException {
        ItemRecord item = itemDao.findById(conn, itemId);
        if (item == null || item.getItemStatus() == ItemStatus.DISPOSED) {
            return;
        }
        ItemStatus target;
        if (claimDao.countForItem(conn, itemId, Constants.CLAIM_APPROVED) > 0) {
            target = ItemStatus.CLAIMED;
        } else if (claimDao.countForItem(conn, itemId, Constants.CLAIM_PENDING) > 0) {
            target = ItemStatus.PENDING;
        } else {
            target = ItemStatus.UNCLAIMED;
        }
        if (target != item.getItemStatus()) {
            itemDao.updateStatus(conn, itemId, target);
        }
    }

    // Runs the work in one transaction: commit if it all succeeds, roll back if anything fails
    private void inTransaction(Work work) throws SQLException, BusinessRuleException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                work.run(conn);
                conn.commit();
            } catch (SQLException | BusinessRuleException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}