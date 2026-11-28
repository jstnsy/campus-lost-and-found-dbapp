package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import lostfound.Constants;
import lostfound.model.ItemRecord;
import lostfound.model.ItemRecord.ItemStatus;


//for the campus locations
import lostfound.dao.CampusLocationDAO;
import lostfound.model.CampusLocation;


// Pop-up form used to add, edit, or view an item.
public class ItemDialog extends JDialog {
    
    private final boolean readOnly;
    private final JTextField itemName = new JTextField(20);
    private final JTextField description = new JTextField(20);
    private final JComboBox<CampusLocation> locationId = new JComboBox<>(); //dropbox with campus locations
    private final JComboBox<String> category = new JComboBox<>(Constants.ITEM_CATEGORIES.toArray(new String[0])); // dropbox with the categories
    private final JTextField dateFound = new JTextField(20);
    private final JTextField foundBy = new JTextField(20);
    private final JComboBox<ItemStatus> itemStatus = new JComboBox<>(ItemStatus.values()); //dropbox with the status

    private ItemRecord result;

    // existing == null means "add"; readOnly means "view"
    public ItemDialog(Window owner, ItemRecord existing, boolean readOnly) {
        super(owner, readOnly ? "View Item" : (existing == null ? "Add Item" : "Edit Item"),
                ModalityType.APPLICATION_MODAL);
        this.readOnly = readOnly;

        loadLocations();

        if (existing != null) {
            itemName.setText(existing.getItemName());
            description.setText(existing.getDescription());
            category.setSelectedItem(existing.getCategory());
            
            //for campus locations
            for (int i = 0; i < locationId.getItemCount(); i++) {
                CampusLocation location = locationId.getItemAt(i);

                if (location.getLocationId() == existing.getLocationId()) {
                    locationId.setSelectedIndex(i);
                    break;
                }
            }

            dateFound.setText(existing.getDateFound().toString());
            foundBy.setText(String.valueOf(existing.getFoundBy()));
            itemStatus.setSelectedItem(existing.getItemStatus());
        } else {
            dateFound.setText(LocalDate.now().toString());
            itemStatus.setSelectedItem(ItemStatus.UNCLAIMED);
        }

        // Status is managed by the claim process. By hand, staff can only
        // mark an item Unclaimed or Disposed.
        if (existing == null) {
            itemStatus.setSelectedItem(ItemStatus.UNCLAIMED);
            itemStatus.setEnabled(false);
        } else if (existing.getItemStatus() == ItemStatus.PENDING
                || existing.getItemStatus() == ItemStatus.CLAIMED) {
            itemStatus.setEnabled(false);   // only a claim can change this
        } else {
            itemStatus.removeItem(ItemStatus.PENDING);
            itemStatus.removeItem(ItemStatus.CLAIMED);
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Item name:"));
        form.add(itemName);
        form.add(new JLabel("Description:"));
        form.add(description);
        form.add(new JLabel("Category:"));
        form.add(category);
        form.add(new JLabel("Location:"));
        form.add(locationId);
        form.add(new JLabel("Date found (YYYY-MM-DD):"));
        form.add(dateFound);
        form.add(new JLabel("Found by (User ID):"));
        form.add(foundBy);
        form.add(new JLabel("Status:"));
        form.add(itemStatus);


        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (readOnly) {
            itemName.setEditable(false);
            description.setEditable(false);
            category.setEnabled(false);
            locationId.setEnabled(false);
            dateFound.setEditable(false);
            foundBy.setEditable(false);
            itemStatus.setEnabled(false);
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

    // The saved user, or null if the dialog was cancelled or closed
    public ItemRecord getResult() {
        return result;
    }

    /*
    // Visitors have no DLSU ID, so their ID box is cleared and disabled
    private void updateIdFieldState() {
        if (readOnly) return;
        boolean visitor = Constants.ROLE_VISITOR.equals(role.getSelectedItem());
        if (visitor) {
            idNumber.setText("");
        }
        idNumber.setEnabled(!visitor);
    }
    */

    private void save() {
        String name = itemName.getText().trim();
        String desc = description.getText().trim();
        String cat = (String) category.getSelectedItem();
        CampusLocation location = (CampusLocation) locationId.getSelectedItem();
        String date = dateFound.getText().trim();
        String user = foundBy.getText().trim();
        
        if (name.isEmpty() || date.isEmpty() || user.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.");
            return;
        }

        if (location == null) {
            JOptionPane.showMessageDialog(this, "Please select a campus location.");
            return;
        }
        // These limits match the column sizes in schema.sql
        if (name.length() > 100) {
            JOptionPane.showMessageDialog(this,
                    "Name is too long.");
            return;
        }

        try {
            int parsedLocationId = location.getLocationId();
            int foundById = Integer.parseInt(user);
            LocalDate parsedDate = LocalDate.parse(date);

            if (foundById <= 0) {
                JOptionPane.showMessageDialog(this,
                        "User ID must be positive number.");
                return;
            }

            result = new ItemRecord(
                0,
                name,
                desc.isEmpty() ? null : desc,
                cat,
                parsedDate,
                (ItemStatus) itemStatus.getSelectedItem(),
                parsedLocationId,
                foundById
            );
            dispose();
        }
        catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "User ID must be valid numbers.");
        } 
        catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD (example: 2026-11-27).");
        }
    }

    private void loadLocations() {
        try {
            List<CampusLocation> locations =
                    new CampusLocationDAO().listAll();

            for (CampusLocation location : locations) {
                locationId.addItem(location);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load campus locations: " + ex.getMessage());
        }
    }

}

/*
CREATE TABLE items (
    item_id     INT AUTO_INCREMENT PRIMARY KEY,
    item_name   VARCHAR(100) NOT NULL,
    description TEXT NULL,
    category    ENUM('Electronics', 'Bags', 'Clothing', 'IDs and Cards', 'Wallets', 'Keys',
                     'Books and Stationery', 'Water Bottles', 'Accessories', 'Other') NOT NULL,
    location_id INT  NOT NULL,
    date_found  DATE NOT NULL,
    found_by    INT  NOT NULL,
    item_status ENUM('Unclaimed', 'Pending', 'Claimed', 'Disposed') NOT NULL DEFAULT 'Unclaimed',
    CONSTRAINT fk_item_location FOREIGN KEY (location_id) REFERENCES campus_locations (location_id),
    CONSTRAINT fk_item_found_by FOREIGN KEY (found_by)    REFERENCES users (user_id)
);


*/