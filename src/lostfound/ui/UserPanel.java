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
import lostfound.dao.UserRecordDAO;
import lostfound.model.UserRecord;

// The "Users" tab: list, filter, view, add, edit, and delete users.
public class UserPanel extends JPanel {

    private static final String ALL = "(All)";

    private final UserRecordDAO dao = new UserRecordDAO();
    private final JComboBox<String> roleFilter = new JComboBox<>();
    private final JComboBox<String> departmentFilter = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "ID Number", "First Name", "Last Name", "Email", "Contact", "Role", "Department"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // edits go through the dialog, not the table
        }
    };
    private final JTable table = new JTable(tableModel);

    public UserPanel() {
        setLayout(new BorderLayout(8, 8));

        roleFilter.addItem(ALL);
        for (String r : Constants.ROLES) {
            roleFilter.addItem(r);
        }
        departmentFilter.addItem(ALL);
        for (String d : Constants.DEPARTMENTS) {
            departmentFilter.addItem(d);
        }

        JButton applyButton = new JButton("Apply Filter");
        applyButton.addActionListener(e -> refresh());
        JButton clearButton = new JButton("Clear Filter");
        clearButton.addActionListener(e -> {
            roleFilter.setSelectedIndex(0);
            departmentFilter.setSelectedIndex(0);
            refresh();
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Role:"));
        filters.add(roleFilter);
        filters.add(new JLabel("Department:"));
        filters.add(departmentFilter);
        filters.add(applyButton);
        filters.add(clearButton);

        JButton viewButton = new JButton("View");
        viewButton.addActionListener(e -> viewSelected());
        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addUser());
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
        String role = ALL.equals(roleFilter.getSelectedItem()) ? null : (String) roleFilter.getSelectedItem();
        String dept = ALL.equals(departmentFilter.getSelectedItem()) ? null : (String) departmentFilter.getSelectedItem();
        try {
            List<UserRecord> users = dao.listFiltered(role, dept);
            tableModel.setRowCount(0);
            for (UserRecord u : users) {
                tableModel.addRow(new Object[] {
                        u.getUserId(), u.getIdNumber(), u.getFirstName(), u.getLastName(), u.getEmail(),
                        u.getContactNumber(), u.getRole(), u.getDepartment()});
            }
        } catch (SQLException ex) {
            showError("Could not load users", ex);
        }
    }

    // The ID of the selected row, or -1 (with a message) if nothing is selected
    private int selectedUserId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a user in the table first.");
            return -1;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void viewSelected() {
        int id = selectedUserId();
        if (id < 0) return;
        try {
            UserRecord u = dao.findById(id);
            if (u == null) {
                JOptionPane.showMessageDialog(this, "That user no longer exists.");
                refresh();
                return;
            }
            new UserDialog(SwingUtilities.getWindowAncestor(this), u, true).setVisible(true);
        } catch (SQLException ex) {
            showError("Could not load the user", ex);
        }
    }

    private void addUser() {
        UserDialog dialog = new UserDialog(SwingUtilities.getWindowAncestor(this), null, false);
        dialog.setVisible(true);
        UserRecord u = dialog.getResult();
        if (u == null) return;   // cancelled
        try {
            dao.add(u);
            refresh();
        } catch (SQLException ex) {
            showError("Could not add the user", ex);
        }
    }

    private void editSelected() {
        int id = selectedUserId();
        if (id < 0) return;
        try {
            UserRecord existing = dao.findById(id);
            if (existing == null) {
                JOptionPane.showMessageDialog(this, "That user no longer exists.");
                refresh();
                return;
            }
            UserDialog dialog = new UserDialog(SwingUtilities.getWindowAncestor(this), existing, false);
            dialog.setVisible(true);
            UserRecord edited = dialog.getResult();
            if (edited == null) return;   // cancelled
            edited.setUserId(id);
            dao.update(edited);
            refresh();
        } catch (SQLException ex) {
            showError("Could not update the user", ex);
        }
    }

    private void deleteSelected() {
        int id = selectedUserId();
        if (id < 0) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete user " + id + "? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(id);
            refresh();
        } catch (SQLException ex) {
            showError("Could not delete the user", ex);
        }
    }

    // Turns common MySQL errors into plain-language messages
    private void showError(String title, SQLException ex) {
        String message;
        if (ex.getErrorCode() == 1451) {
            message = "This user is still referenced by items or claims, so it cannot be deleted.";
        } else if (ex.getErrorCode() == 1062) {
            message = ex.getMessage().contains("id_number")
                    ? "A user with this ID number already exists."
                    : "A user with this email already exists.";
        } else {
            message = ex.getMessage();
        }
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}