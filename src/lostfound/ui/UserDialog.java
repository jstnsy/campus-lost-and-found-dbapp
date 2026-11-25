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
import lostfound.model.UserRecord;

// Pop-up form used to add, edit, or view a user.
public class UserDialog extends JDialog {

    private static final String NONE = "(none)";

    private final boolean readOnly;
    private final JTextField idNumber = new JTextField(20);
    private final JTextField firstName = new JTextField(20);
    private final JTextField lastName = new JTextField(20);
    private final JTextField email = new JTextField(20);
    private final JTextField contactNumber = new JTextField(20);
    private final JComboBox<String> role = new JComboBox<>(Constants.ROLES.toArray(new String[0]));
    private final JComboBox<String> department = new JComboBox<>();

    private UserRecord result;   // stays null if the user cancels

    // existing == null means "add"; readOnly means "view"
    public UserDialog(Window owner, UserRecord existing, boolean readOnly) {
        super(owner, readOnly ? "View User" : (existing == null ? "Add User" : "Edit User"),
                ModalityType.APPLICATION_MODAL);
        this.readOnly = readOnly;

        department.addItem(NONE);
        for (String d : Constants.DEPARTMENTS) {
            department.addItem(d);
        }

        if (existing != null) {
            idNumber.setText(existing.getIdNumber() == null ? "" : existing.getIdNumber());
            firstName.setText(existing.getFirstName());
            lastName.setText(existing.getLastName());
            email.setText(existing.getEmail());
            contactNumber.setText(existing.getContactNumber() == null ? "" : existing.getContactNumber());
            role.setSelectedItem(existing.getRole());
            department.setSelectedItem(existing.getDepartment() == null ? NONE : existing.getDepartment());
        }

        // Added after the fields are filled in, so loading a user does not clear its ID
        role.addActionListener(e -> updateIdFieldState());
        updateIdFieldState();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Role:"));           form.add(role);
        form.add(new JLabel("ID number:"));      form.add(idNumber);
        form.add(new JLabel("First name:"));     form.add(firstName);
        form.add(new JLabel("Last name:"));      form.add(lastName);
        form.add(new JLabel("Email:"));          form.add(email);
        form.add(new JLabel("Contact number:")); form.add(contactNumber);
        form.add(new JLabel("Department:"));     form.add(department);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (readOnly) {
            idNumber.setEditable(false);
            firstName.setEditable(false);
            lastName.setEditable(false);
            email.setEditable(false);
            contactNumber.setEditable(false);
            role.setEnabled(false);
            department.setEnabled(false);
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
    public UserRecord getResult() {
        return result;
    }

    // Visitors have no DLSU ID, so their ID box is cleared and disabled
    private void updateIdFieldState() {
        if (readOnly) return;
        boolean visitor = Constants.ROLE_VISITOR.equals(role.getSelectedItem());
        if (visitor) {
            idNumber.setText("");
        }
        idNumber.setEnabled(!visitor);
    }

    private void save() {
        String id = idNumber.getText().trim();
        String first = firstName.getText().trim();
        String last = lastName.getText().trim();
        String mail = email.getText().trim();
        String contact = contactNumber.getText().trim();
        boolean visitor = Constants.ROLE_VISITOR.equals(role.getSelectedItem());

        if (!visitor && !id.matches("\\d{8}")) {
            JOptionPane.showMessageDialog(this,
                    "Students, faculty, and staff need an ID number of exactly 8 digits (for example 12345926).");
            return;
        }
        if (first.isEmpty() || last.isEmpty() || mail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "First name, last name, and email are required.");
            return;
        }
        if (!mail.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
            return;
        }
        // These limits match the column sizes in schema.sql
        if (first.length() > 50 || last.length() > 50 || mail.length() > 100 || contact.length() > 20) {
            JOptionPane.showMessageDialog(this,
                    "A field is too long (names: 50, email: 100, contact number: 20 characters).");
            return;
        }

        String dept = NONE.equals(department.getSelectedItem()) ? null : (String) department.getSelectedItem();
        result = new UserRecord(visitor ? null : id, first, last, mail,
                contact.isEmpty() ? null : contact,
                (String) role.getSelectedItem(), dept);
        dispose();
    }
}