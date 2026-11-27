package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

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
import lostfound.model.ItemRecord;

// The "item" tab: list, filter, view, add, edit, and delete items.
public class ItemPanel extends JPanel {

    private static final String ALL = "(All)";

    private final ItemRecordDAO dao = new ItemRecordDAO();
    //changed the filters
    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] { "ID", "Item Name", "Description", "Category", "Location", "Date Found", "Found By", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // edits go through the dialog, not the table
        }
    };
    private final JTable table = new JTable(tableModel);

    public ItemPanel() {
        setLayout(new BorderLayout(8, 8));

        //changed the filters
        statusFilter.addItem(ALL);
        for (ItemRecord.ItemStatus status : ItemRecord.ItemStatus.values()) {
            statusFilter.addItem(status.name());
        }
        JButton applyButton = new JButton("Apply Filter");
        applyButton.addActionListener(e -> refresh());
        JButton clearButton = new JButton("Clear Filter");
        clearButton.addActionListener(e -> {
            statusFilter.setSelectedIndex(0);
            refresh();
        });
        
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Status:"));
        filters.add(statusFilter);
        filters.add(applyButton);
        filters.add(clearButton);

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

    // Reloads the table using the current filter choices
    private void refresh() {
        String status = ALL.equals(statusFilter.getSelectedItem()) ? null : (String) statusFilter.getSelectedItem();
        try {
            List<ItemRecord> items;

            if (status == null) {
                items = dao.listAll();
            } else {
                items = dao.listByStatus(ItemRecord.ItemStatus.valueOf(status));
            }


            tableModel.setRowCount(0);
            
            for (ItemRecord i : items) {
                tableModel.addRow(new Object[] {
                    i.getItem_id(),
                    i.getItem_name(),
                    i.getDescription(),
                    i.getCategory(),
                    i.getLocation_buildingandarea(),
                    i.getDate_found(),
                    i.getFound_by(),
                    i.getItem_status()
                });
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
                JOptionPane.showMessageDialog(this, "That user no longer exists.");
                refresh();
                return;
            }
            ItemDialog dialog = new ItemDialog(SwingUtilities.getWindowAncestor(this), existing, false);
            dialog.setVisible(true);
            ItemRecord edited = dialog.getResult();
            if (edited == null) return;   // cancelled
            edited.setItem_id(id);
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