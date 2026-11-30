package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import lostfound.Constants;
import lostfound.model.CampusLocation;

// Pop-up form used to add, edit, or view a campus location.
public class LocationDialog extends JDialog {

    private final JTextField buildingName = new JTextField(25);
    private final JTextField specificArea = new JTextField(25);
    private final JComboBox<String> locationType =
            new JComboBox<>(Constants.LOCATION_TYPES.toArray(new String[0]));

    private CampusLocation result;   // stays null if the user cancels

    // existing == null means "add"; readOnly means "view"
    public LocationDialog(Window owner, CampusLocation existing, boolean readOnly) {
        super(owner, readOnly ? "View Location" : (existing == null ? "Add Location" : "Edit Location"),
                ModalityType.APPLICATION_MODAL);

        if (existing != null) {
            buildingName.setText(existing.getBuildingName());
            specificArea.setText(existing.getSpecificArea());
            locationType.setSelectedItem(existing.getLocationType());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Building name:"));  form.add(buildingName);
        form.add(new JLabel("Specific area:"));  form.add(specificArea);
        form.add(new JLabel("Location type:"));  form.add(locationType);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (readOnly) {
            buildingName.setEditable(false);
            specificArea.setEditable(false);
            locationType.setEnabled(false);
            JButton close = new JButton("Close");
            close.addActionListener(e -> dispose());
            buttons.add(close);
        } else {
            JButton save = new JButton("Save");
            save.addActionListener(e -> save());
            JButton cancel = new JButton("Cancel");
            cancel.addActionListener(e -> dispose());
            buttons.add(save);
            buttons.add(cancel);
        }

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    // The saved location, or null if the dialog was cancelled or closed
    public CampusLocation getResult() {
        return result;
    }

    private void save() {
        String building = buildingName.getText().trim();
        String area = specificArea.getText().trim();

        if (building.isEmpty() || area.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Building name and specific area are required.");
            return;
        }
        // These limits match the column sizes in schema.sql
        if (building.length() > 100 || area.length() > 100) {
            JOptionPane.showMessageDialog(this, "Building name and specific area are at most 100 characters.");
            return;
        }
        result = new CampusLocation(building, area, (String) locationType.getSelectedItem());
        dispose();
    }
}