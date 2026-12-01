package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import lostfound.Constants;
import lostfound.dao.CampusLocationDAO;
import lostfound.dao.UserRecordDAO;
import lostfound.model.CampusLocation;
import lostfound.model.ItemRecord;
import lostfound.model.ItemRecord.ItemStatus;
import lostfound.model.UserRecord;

// Pop-up form used to add, edit, or view an item.
public class ItemDialog extends JDialog {

    private final JTextField itemName = new JTextField(25);
    private final JTextField description = new JTextField(25);
    private final JComboBox<String> category =
            new JComboBox<>(Constants.ITEM_CATEGORIES.toArray(new String[0]));
    private final JComboBox<CampusLocation> location = new JComboBox<>();
    private final JTextField dateFound = new JTextField(25);
    private final JComboBox<UserRecord> foundBy = new JComboBox<>();
    private final JComboBox<ItemStatus> itemStatus = new JComboBox<>(ItemStatus.values());

    private ItemRecord result;   // stays null if the user cancels

    // existing == null means "add"; readOnly means "view"
    public ItemDialog(Window owner, ItemRecord existing, boolean readOnly) {
        super(owner, readOnly ? "View Item" : (existing == null ? "Add Item" : "Edit Item"),
                ModalityType.APPLICATION_MODAL);

        loadChoices();

        // Show readable text in the dropdowns instead of the long toString()
        location.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof CampusLocation) {
                    CampusLocation c = (CampusLocation) value;
                    setText(c.getBuildingName() + " - " + c.getSpecificArea());
                }
                return this;
            }
        });
        foundBy.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof UserRecord) {
                    UserRecord u = (UserRecord) value;
                    setText(u.getFirstName() + " " + u.getLastName() + " (" + u.getRole() + ")");
                }
                return this;
            }
        });

        if (existing != null) {
            itemName.setText(existing.getItemName());
            description.setText(existing.getDescription() == null ? "" : existing.getDescription());
            category.setSelectedItem(existing.getCategory());
            for (int i = 0; i < location.getItemCount(); i++) {
                if (location.getItemAt(i).getLocationId() == existing.getLocationId()) {
                    location.setSelectedIndex(i);
                    break;
                }
            }
            for (int i = 0; i < foundBy.getItemCount(); i++) {
                if (foundBy.getItemAt(i).getUserId() == existing.getFoundBy()) {
                    foundBy.setSelectedIndex(i);
                    break;
                }
            }
            dateFound.setText(existing.getDateFound().toString());
            itemStatus.setSelectedItem(existing.getItemStatus());
        } else {
            dateFound.setText(LocalDate.now().toString());
            itemStatus.setSelectedItem(ItemStatus.UNCLAIMED);
        }

        // Status is managed by the claim process. By hand, staff can only
        // mark an item Unclaimed or Disposed.
        if (existing == null) {
            itemStatus.setEnabled(false);   // a new item is always Unclaimed
        } else if (existing.getItemStatus() == ItemStatus.PENDING
                || existing.getItemStatus() == ItemStatus.CLAIMED) {
            itemStatus.setEnabled(false);   // only a claim can change this
        } else {
            itemStatus.removeItem(ItemStatus.PENDING);
            itemStatus.removeItem(ItemStatus.CLAIMED);
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Item name:"));                 form.add(itemName);
        form.add(new JLabel("Description:"));               form.add(description);
        form.add(new JLabel("Category:"));                  form.add(category);
        form.add(new JLabel("Location:"));                  form.add(location);
        form.add(new JLabel("Date found (YYYY-MM-DD):"));   form.add(dateFound);
        form.add(new JLabel("Found by:"));                  form.add(foundBy);
        form.add(new JLabel("Status:"));                    form.add(itemStatus);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (readOnly) {
            itemName.setEditable(false);
            description.setEditable(false);
            category.setEnabled(false);
            location.setEnabled(false);
            dateFound.setEditable(false);
            foundBy.setEnabled(false);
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

    // The saved item, or null if the dialog was cancelled or closed
    public ItemRecord getResult() {
        return result;
    }

    private void save() {
        String name = itemName.getText().trim();
        String desc = description.getText().trim();
        String date = dateFound.getText().trim();
        CampusLocation loc = (CampusLocation) location.getSelectedItem();
        UserRecord finder = (UserRecord) foundBy.getSelectedItem();

        if (name.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Item name and date found are required.");
            return;
        }
        if (loc == null) {
            JOptionPane.showMessageDialog(this, "Please select a campus location.");
            return;
        }
        if (finder == null) {
            JOptionPane.showMessageDialog(this, "Please select who found the item.");
            return;
        }
        // This limit matches the column size in schema.sql
        if (name.length() > 100) {
            JOptionPane.showMessageDialog(this, "The item name is at most 100 characters.");
            return;
        }

        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD (example: 2026-11-27).");
            return;
        }
        if (parsedDate.isAfter(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "The date found cannot be in the future.");
            return;
        }

        result = new ItemRecord(
                0,
                name,
                desc.isEmpty() ? null : desc,
                (String) category.getSelectedItem(),
                parsedDate,
                (ItemStatus) itemStatus.getSelectedItem(),
                loc.getLocationId(),
                finder.getUserId());
        dispose();
    }

    // Loads the location and user choices fresh each time the form opens
    private void loadChoices() {
        try {
            for (CampusLocation c : new CampusLocationDAO().listAll()) {
                location.addItem(c);
            }
            for (UserRecord u : new UserRecordDAO().listAll()) {
                foundBy.addItem(u);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load locations and users: " + ex.getMessage());
        }
    }
}