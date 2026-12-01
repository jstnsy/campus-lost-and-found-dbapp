package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import lostfound.Constants;
import lostfound.dao.ItemRecordDAO;
import lostfound.dao.CampusLocationDAO;
import lostfound.dao.UserRecordDAO;
import lostfound.model.CampusLocation;
import lostfound.model.UserRecord;
import lostfound.model.ItemRecord;

// The "Items" tab: list, filter, view, add, edit, and delete items.
public class ItemPanel extends JPanel {

    private static final String ALL = "(All)";

    private final ItemRecordDAO dao = new ItemRecordDAO();
    private final CampusLocationDAO locationDao = new CampusLocationDAO();
    private final UserRecordDAO userDao = new UserRecordDAO();
    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private final JComboBox<String> yearFilter = new JComboBox<>();
    private final JComboBox<String> monthFilter = new JComboBox<>();   // index 0 = (All), 1-12 = January-December
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "Item Name", "Description", "Category", "Location", "Date Found", "Found By", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // edits go through the dialog, not the table
        }
    };
    private final JTable table = new JTable(tableModel);

    public ItemPanel() {
        setLayout(new BorderLayout(8, 8));

        statusFilter.addItem(ALL);
        for (ItemRecord.ItemStatus status : ItemRecord.ItemStatus.values()) {
            statusFilter.addItem(status.name());
        }

        categoryFilter.addItem(ALL);
        for (String c : Constants.ITEM_CATEGORIES) {
            categoryFilter.addItem(c);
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
            categoryFilter.setSelectedIndex(0);
            yearFilter.setSelectedIndex(0);
            monthFilter.setSelectedIndex(0);
            refresh();
        });

        // Two rows so everything fits in the window
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Status:"));
        row1.add(statusFilter);
        row1.add(new JLabel("Category:"));
        row1.add(categoryFilter);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Year found:"));
        row2.add(yearFilter);
        row2.add(new JLabel("Month found:"));
        row2.add(monthFilter);
        row2.add(applyButton);
        row2.add(clearButton);

        JPanel filters = new JPanel(new GridLayout(2, 1));
        filters.add(row1);
        filters.add(row2);

        JButton viewButton = new JButton("View");
        viewButton.addActionListener(e -> viewSelected());
        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addItem());
        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> editSelected());
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteSelected());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(viewButton);
        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(filters, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        refresh();
    }

    // Reloads the table using all four filter choices; "(All)" means no filter
    public void refresh() {
        String statusText = (String) statusFilter.getSelectedItem();
        ItemRecord.ItemStatus status = ALL.equals(statusText) ? null : ItemRecord.ItemStatus.valueOf(statusText);

        String category = ALL.equals(categoryFilter.getSelectedItem()) ? null : (String) categoryFilter.getSelectedItem();

        Integer year = ALL.equals(yearFilter.getSelectedItem())
                ? null : Integer.valueOf((String) yearFilter.getSelectedItem());

        Integer month = monthFilter.getSelectedIndex() == 0
                ? null : Integer.valueOf(monthFilter.getSelectedIndex());

        try {
            List<ItemRecord> items = dao.listFiltered(status, category, year, month);

            // Load names once instead of once per row
            Map<Integer, String> locationNames = new HashMap<>();
            for (CampusLocation c : locationDao.listAll()) {
                locationNames.put(c.getLocationId(), c.getBuildingName() + " - " + c.getSpecificArea());
            }
            Map<Integer, String> userNames = new HashMap<>();
            for (UserRecord u : userDao.listAll()) {
                userNames.put(u.getUserId(), u.getFirstName() + " " + u.getLastName());
            }

            tableModel.setRowCount(0);
            for (ItemRecord i : items) {
                tableModel.addRow(new Object[] {
                        i.getItemId(),
                        i.getItemName(),
                        i.getDescription(),
                        i.getCategory(),
                        locationNames.get(i.getLocationId()),
                        i.getDateFound(),
                        userNames.get(i.getFoundBy()),
                        i.getItemStatus()});
            }
        } catch (SQLException ex) {
            showError("Could not load items", ex);
        }
    }

    // The ID of the selected row, or -1 (with a message) if nothing is selected
    private int selectedItemId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item in the table first.");
            return -1;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void viewSelected() {
        int id = selectedItemId();
        if (id < 0) return;
        try {
            ItemRecord i = dao.findById(id);
            if (i == null) {
                JOptionPane.showMessageDialog(this, "That item no longer exists.");
                refresh();
                return;
            }
            new ItemDialog(SwingUtilities.getWindowAncestor(this), i, true).setVisible(true);
        } catch (SQLException ex) {
            showError("Could not load the item", ex);
        }
    }

    private void addItem() {
        ItemDialog dialog = new ItemDialog(SwingUtilities.getWindowAncestor(this), null, false);
        dialog.setVisible(true);
        ItemRecord i = dialog.getResult();
        if (i == null) return;   // cancelled
        try {
            dao.add(i);
            refresh();
        } catch (SQLException ex) {
            showError("Could not add the item", ex);
        }
    }

    private void editSelected() {
        int id = selectedItemId();
        if (id < 0) return;
        try {
            ItemRecord existing = dao.findById(id);
            if (existing == null) {
                JOptionPane.showMessageDialog(this, "That item no longer exists.");
                refresh();
                return;
            }
            ItemDialog dialog = new ItemDialog(SwingUtilities.getWindowAncestor(this), existing, false);
            dialog.setVisible(true);
            ItemRecord edited = dialog.getResult();
            if (edited == null) return;   // cancelled
            edited.setItemId(id);
            dao.update(edited);
            refresh();
        } catch (SQLException ex) {
            showError("Could not update the item", ex);
        }
    }

    private void deleteSelected() {
        int id = selectedItemId();
        if (id < 0) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete item " + id + "? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(id);
            refresh();
        } catch (SQLException ex) {
            showError("Could not delete the item", ex);
        }
    }

    // Turns common MySQL errors into plain-language messages
    private void showError(String title, SQLException ex) {
        String message;
        if (ex.getErrorCode() == 1451) {
            message = "This item is still referenced by a claim, so it cannot be deleted.";
        } else if (ex.getErrorCode() == 1452) {
            message = "The selected location or user does not exist.";
        } else {
            message = ex.getMessage();
        }
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}