package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import lostfound.Constants;
import lostfound.dao.ClaimRecordDAO;
import lostfound.dao.ItemRecordDAO;
import lostfound.dao.UserRecordDAO;
import lostfound.model.ClaimRecord;
import lostfound.model.ItemRecord;
import lostfound.model.ItemRecord.ItemStatus;
import lostfound.model.UserRecord;
import lostfound.service.BusinessRuleException;
import lostfound.service.ClaimService;

// The "Claims" tab: list, filter, view, file, edit the reason of, approve, reject, and delete claims.
public class ClaimPanel extends JPanel {

    private static final String ALL = "(All)";

    private final ClaimRecordDAO claimDao = new ClaimRecordDAO();
    private final ItemRecordDAO itemDao = new ItemRecordDAO();
    private final UserRecordDAO userDao = new UserRecordDAO();
    private final ClaimService service = new ClaimService();

    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JComboBox<String> yearFilter = new JComboBox<>();
    private final JComboBox<String> monthFilter = new JComboBox<>();   // index 0 = (All), 1-12 = January-December
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "Item", "Claimant", "Date Filed", "Status", "Processed By", "Date Processed"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public ClaimPanel() {
        setLayout(new BorderLayout(8, 8));

        statusFilter.addItem(ALL);
        for (String s : Constants.CLAIM_STATUSES) {
            statusFilter.addItem(s);
        }
        yearFilter.addItem(ALL);
        int thisYear = LocalDate.now().getYear();
        for (int y = thisYear; y >= thisYear - 5; y--) {
            yearFilter.addItem(String.valueOf(y));
        }
        monthFilter.addItem(ALL);
        for (Month m : Month.values()) {
            monthFilter.addItem(m.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }

        JButton applyButton = new JButton("Apply Filter");
        applyButton.addActionListener(e -> refresh());
        JButton clearButton = new JButton("Clear Filter");
        clearButton.addActionListener(e -> {
            statusFilter.setSelectedIndex(0);
            yearFilter.setSelectedIndex(0);
            monthFilter.setSelectedIndex(0);
            refresh();
        });

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Status:"));
        row1.add(statusFilter);
        row1.add(new JLabel("Year filed:"));
        row1.add(yearFilter);
        row1.add(new JLabel("Month filed:"));
        row1.add(monthFilter);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(applyButton);
        row2.add(clearButton);
        JPanel filters = new JPanel(new GridLayout(2, 1));
        filters.add(row1);
        filters.add(row2);

        JButton viewButton = new JButton("View");
        viewButton.addActionListener(e -> viewSelected());
        JButton fileButton = new JButton("File Claim");
        fileButton.addActionListener(e -> fileClaim());
        JButton editButton = new JButton("Edit Reason");
        editButton.addActionListener(e -> editReason());
        JButton approveButton = new JButton("Approve");
        approveButton.addActionListener(e -> decideSelected(true));
        JButton rejectButton = new JButton("Reject");
        rejectButton.addActionListener(e -> decideSelected(false));
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteSelected());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(viewButton);
        actions.add(fileButton);
        actions.add(editButton);
        actions.add(approveButton);
        actions.add(rejectButton);
        actions.add(deleteButton);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(filters, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        refresh();
    }

    // Reloads the table using the three filters; "(All)" means no filter
    private void refresh() {
        String status = ALL.equals(statusFilter.getSelectedItem()) ? null : (String) statusFilter.getSelectedItem();
        Integer year = ALL.equals(yearFilter.getSelectedItem())
                ? null : Integer.valueOf((String) yearFilter.getSelectedItem());
        Integer month = monthFilter.getSelectedIndex() == 0
                ? null : Integer.valueOf(monthFilter.getSelectedIndex());
        try {
            List<ClaimRecord> claims = claimDao.listFiltered(status, year, month);

            // Load names once instead of once per row
            Map<Integer, String> itemNames = new HashMap<>();
            for (ItemRecord i : itemDao.listAll()) {
                itemNames.put(i.getItemId(), i.getItemId() + " - " + i.getItemName());
            }
            Map<Integer, String> userNames = new HashMap<>();
            for (UserRecord u : userDao.listAll()) {
                userNames.put(u.getUserId(), u.getFirstName() + " " + u.getLastName());
            }

            tableModel.setRowCount(0);
            for (ClaimRecord c : claims) {
                tableModel.addRow(new Object[] {
                        c.getClaimId(),
                        itemNames.get(c.getItemId()),
                        userNames.get(c.getClaimantId()),
                        c.getClaimDate(),
                        c.getClaimStatus(),
                        c.getProcessedBy() == null ? "" : userNames.get(c.getProcessedBy()),
                        c.getProcessedDate()});
            }
        } catch (SQLException ex) {
            showError("Could not load claims", ex);
        }
    }

    // The ID of the selected row, or -1 (with a message) if nothing is selected
    private int selectedClaimId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a claim in the table first.");
            return -1;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void viewSelected() {
        int id = selectedClaimId();
        if (id < 0) return;
        try {
            ClaimRecord c = claimDao.findById(id);
            if (c == null) {
                JOptionPane.showMessageDialog(this, "That claim no longer exists.");
                refresh();
                return;
            }
            ItemRecord item = itemDao.findById(c.getItemId());
            UserRecord claimant = userDao.findById(c.getClaimantId());
            UserRecord staff = c.getProcessedBy() == null ? null : userDao.findById(c.getProcessedBy());

            String text = "Claim ID: " + c.getClaimId()
                    + "\nItem: " + (item == null ? c.getItemId() : item.getItemId() + " - " + item.getItemName())
                    + "\nClaimant: " + (claimant == null ? c.getClaimantId()
                            : claimant.getFirstName() + " " + claimant.getLastName() + " (" + claimant.getRole() + ")")
                    + "\nDate filed: " + c.getClaimDate()
                    + "\nStatus: " + c.getClaimStatus()
                    + "\nProcessed by: " + (staff == null ? "-" : staff.getFirstName() + " " + staff.getLastName())
                    + "\nDate processed: " + (c.getProcessedDate() == null ? "-" : c.getProcessedDate())
                    + "\n\nReason:\n" + c.getClaimReason();
            JTextArea area = new JTextArea(text, 14, 40);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JScrollPane pane = new JScrollPane(area);
            pane.setPreferredSize(new Dimension(450, 280));
            JOptionPane.showMessageDialog(this, pane, "View Claim", JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException ex) {
            showError("Could not load the claim", ex);
        }
    }

    private void fileClaim() {
        try {
            // Only items that can still be claimed, and users who are allowed to claim
            List<ItemRecord> items = new ArrayList<>();
            for (ItemRecord i : itemDao.listAll()) {
                if (i.getItemStatus() == ItemStatus.UNCLAIMED || i.getItemStatus() == ItemStatus.PENDING) {
                    items.add(i);
                }
            }
            List<UserRecord> claimants = new ArrayList<>();
            for (UserRecord u : userDao.listAll()) {
                if (Constants.CLAIMANT_ROLES.contains(u.getRole())) {
                    claimants.add(u);
                }
            }
            if (items.isEmpty() || claimants.isEmpty()) {
                JOptionPane.showMessageDialog(this, "There is no claimable item or eligible claimant.");
                return;
            }

            ClaimDialog dialog = new ClaimDialog(SwingUtilities.getWindowAncestor(this), items, claimants);
            dialog.setVisible(true);
            if (!dialog.isConfirmed()) return;   // cancelled

            service.fileClaim(dialog.getItemId(), dialog.getClaimantId(), dialog.getReason());
            refresh();
        } catch (BusinessRuleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot file claim", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showError("Could not file the claim", ex);
        }
    }

    private void editReason() {
        int id = selectedClaimId();
        if (id < 0) return;
        try {
            ClaimRecord c = claimDao.findById(id);
            if (c == null) {
                JOptionPane.showMessageDialog(this, "That claim no longer exists.");
                refresh();
                return;
            }
            if (!Constants.CLAIM_PENDING.equals(c.getClaimStatus())) {
                JOptionPane.showMessageDialog(this, "Only a pending claim can be edited.");
                return;
            }
            Object input = JOptionPane.showInputDialog(this, "Claim reason:", "Edit Claim Reason",
                    JOptionPane.PLAIN_MESSAGE, null, null, c.getClaimReason());
            if (input == null) return;   // cancelled
            service.updateReason(id, (String) input);
            refresh();
        } catch (BusinessRuleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot edit claim", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showError("Could not update the claim", ex);
        }
    }

    // Asks which staff member is deciding, then approves or rejects the selected claim
    private void decideSelected(boolean approve) {
        int id = selectedClaimId();
        if (id < 0) return;
        try {
            List<UserRecord> staff = userDao.listFiltered(Constants.ROLE_STAFF, null);
            if (staff.isEmpty()) {
                JOptionPane.showMessageDialog(this, "There is no Lost and Found Staff user to process claims.");
                return;
            }
            String[] labels = new String[staff.size()];
            for (int i = 0; i < staff.size(); i++) {
                labels[i] = staff.get(i).getFirstName() + " " + staff.get(i).getLastName();
            }
            String question = approve
                    ? "Who is approving this claim?\n(The item's other pending claims will be rejected.)"
                    : "Who is rejecting this claim?";
            Object chosen = JOptionPane.showInputDialog(this, question,
                    approve ? "Approve Claim" : "Reject Claim",
                    JOptionPane.QUESTION_MESSAGE, null, labels, labels[0]);
            if (chosen == null) return;   // cancelled
            int staffId = staff.get(Arrays.asList(labels).indexOf(chosen)).getUserId();

            if (approve) {
                service.approve(id, staffId);
            } else {
                service.reject(id, staffId);
            }
            refresh();
        } catch (BusinessRuleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot process claim", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showError("Could not process the claim", ex);
        }
    }

    private void deleteSelected() {
        int id = selectedClaimId();
        if (id < 0) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete claim " + id + "? The item's status will be updated. This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            service.deleteClaim(id);
            refresh();
        } catch (BusinessRuleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot delete claim", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showError("Could not delete the claim", ex);
        }
    }

    private void showError(String title, SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
    }
}