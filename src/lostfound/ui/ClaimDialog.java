package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import lostfound.model.ItemRecord;
import lostfound.model.UserRecord;

// Pop-up form for filing a new claim.
public class ClaimDialog extends JDialog {

    private final JComboBox<ItemRecord> itemBox = new JComboBox<>();
    private final JComboBox<UserRecord> claimantBox = new JComboBox<>();
    private final JTextArea reason = new JTextArea(4, 30);

    private boolean confirmed = false;

    public ClaimDialog(Window owner, List<ItemRecord> items, List<UserRecord> claimants) {
        super(owner, "File Claim", ModalityType.APPLICATION_MODAL);

        for (ItemRecord i : items) {
            itemBox.addItem(i);
        }
        for (UserRecord u : claimants) {
            claimantBox.addItem(u);
        }

        // Show readable text in the dropdowns instead of the long toString()
        itemBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ItemRecord) {
                    ItemRecord i = (ItemRecord) value;
                    setText(i.getItemId() + " - " + i.getItemName() + " (" + i.getItemStatus() + ")");
                }
                return this;
            }
        });
        claimantBox.setRenderer(new DefaultListCellRenderer() {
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

        JPanel pickers = new JPanel(new GridLayout(0, 2, 8, 8));
        pickers.add(new JLabel("Item:"));
        pickers.add(itemBox);
        pickers.add(new JLabel("Claimant:"));
        pickers.add(claimantBox);

        reason.setLineWrap(true);
        reason.setWrapStyleWord(true);
        JPanel reasonPanel = new JPanel(new BorderLayout(4, 4));
        reasonPanel.add(new JLabel("Reason (how can the claimant prove it is theirs?):"), BorderLayout.NORTH);
        reasonPanel.add(new JScrollPane(reason), BorderLayout.CENTER);

        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(pickers, BorderLayout.NORTH);
        form.add(reasonPanel, BorderLayout.CENTER);

        JButton save = new JButton("File Claim");
        save.addActionListener(e -> save());
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(save);
        buttons.add(cancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isConfirmed() { return confirmed; }

    public int getItemId() { return ((ItemRecord) itemBox.getSelectedItem()).getItemId(); }

    public int getClaimantId() { return ((UserRecord) claimantBox.getSelectedItem()).getUserId(); }

    public String getReason() { return reason.getText().trim(); }

    private void save() {
        if (itemBox.getSelectedItem() == null || claimantBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Choose an item and a claimant.");
            return;
        }
        if (reason.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "A reason for the claim is required.");
            return;
        }
        confirmed = true;
        dispose();
    }
}