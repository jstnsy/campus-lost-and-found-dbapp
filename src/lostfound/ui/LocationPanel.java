package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.TreeSet;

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
import lostfound.dao.CampusLocationDAO;
import lostfound.model.CampusLocation;

// The "Locations" tab: list, filter, view, add, edit, and delete campus locations.
public class LocationPanel extends JPanel {

    private static final String ALL = "(All)";

    private final CampusLocationDAO dao = new CampusLocationDAO();
    private final JComboBox<String> typeFilter = new JComboBox<>();
    private final JComboBox<String> buildingFilter = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "Building", "Specific Area", "Type"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // edits go through the dialog, not the table
        }
    };
    private final JTable table = new JTable(tableModel);

    public LocationPanel() {
        setLayout(new BorderLayout(8, 8));

        typeFilter.addItem(ALL);
        for (String t : Constants.LOCATION_TYPES) {
            typeFilter.addItem(t);
        }
        reloadBuildingFilter();

        JButton applyButton = new JButton("Apply Filter");
        applyButton.addActionListener(e -> refresh());
        JButton clearButton = new JButton("Clear Filter");
        clearButton.addActionListener(e -> {
            typeFilter.setSelectedIndex(0);
            buildingFilter.setSelectedIndex(0);
            refresh();
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Type:"));
        filters.add(typeFilter);
        filters.add(new JLabel("Building:"));
        filters.add(buildingFilter);
        filters.add(applyButton);
        filters.add(clearButton);

        JButton viewButton = new JButton("View");
        viewButton.addActionListener(e -> viewSelected());
        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addLocation());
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

    // Fills the building dropdown with each distinct building name, keeping the current choice
    private void reloadBuildingFilter() {
        Object selected = buildingFilter.getSelectedItem();
        buildingFilter.removeAllItems();
        buildingFilter.addItem(ALL);
        try {
            TreeSet<String> buildings = new TreeSet<>();
            for (CampusLocation c : dao.listAll()) {
                buildings.add(c.getBuildingName());
            }
            for (String b : buildings) {
                buildingFilter.addItem(b);
            }
            if (selected != null) {
                buildingFilter.setSelectedItem(selected);
            }
        } catch (SQLException ex) {
            showError("Could not load buildings", ex);
        }
    }

    // Reloads the table using the current filter choices
    private void refresh() {
        String type = ALL.equals(typeFilter.getSelectedItem()) ? null : (String) typeFilter.getSelectedItem();
        String building = ALL.equals(buildingFilter.getSelectedItem()) ? null : (String) buildingFilter.getSelectedItem();
        try {
            List<CampusLocation> locations = dao.listFiltered(type, building);
            tableModel.setRowCount(0);
            for (CampusLocation c : locations) {
                tableModel.addRow(new Object[] {
                        c.getLocationId(), c.getBuildingName(), c.getSpecificArea(), c.getLocationType()});
            }
        } catch (SQLException ex) {
            showError("Could not load locations", ex);
        }
    }

    // The ID of the selected row, or -1 (with a message) if nothing is selected
    private int selectedLocationId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a location in the table first.");
            return -1;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void viewSelected() {
        int id = selectedLocationId();
        if (id < 0) return;
        try {
            CampusLocation c = dao.findById(id);
            if (c == null) {
                JOptionPane.showMessageDialog(this, "That location no longer exists.");
                refresh();
                return;
            }
            new LocationDialog(SwingUtilities.getWindowAncestor(this), c, true).setVisible(true);
        } catch (SQLException ex) {
            showError("Could not load the location", ex);
        }
    }

    private void addLocation() {
        LocationDialog dialog = new LocationDialog(SwingUtilities.getWindowAncestor(this), null, false);
        dialog.setVisible(true);
        CampusLocation c = dialog.getResult();
        if (c == null) return;   // cancelled
        try {
            dao.add(c);
            reloadBuildingFilter();   // a new building may have appeared
            refresh();
        } catch (SQLException ex) {
            showError("Could not add the location", ex);
        }
    }

    private void editSelected() {
        int id = selectedLocationId();
        if (id < 0) return;
        try {
            CampusLocation existing = dao.findById(id);
            if (existing == null) {
                JOptionPane.showMessageDialog(this, "That location no longer exists.");
                refresh();
                return;
            }
            LocationDialog dialog = new LocationDialog(SwingUtilities.getWindowAncestor(this), existing, false);
            dialog.setVisible(true);
            CampusLocation edited = dialog.getResult();
            if (edited == null) return;   // cancelled
            edited.setLocationId(id);
            dao.update(edited);
            reloadBuildingFilter();
            refresh();
        } catch (SQLException ex) {
            showError("Could not update the location", ex);
        }
    }

    private void deleteSelected() {
        int id = selectedLocationId();
        if (id < 0) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete location " + id + "? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(id);
            reloadBuildingFilter();
            refresh();
        } catch (SQLException ex) {
            showError("Could not delete the location", ex);
        }
    }

    // Turns common MySQL errors into plain-language messages
    private void showError(String title, SQLException ex) {
        String message;
        if (ex.getErrorCode() == 1451) {
            message = "This location is still used by items, so it cannot be deleted.";
        } else if (ex.getErrorCode() == 1062) {
            message = "This building and area already exists.";
        } else {
            message = ex.getMessage();
        }
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}