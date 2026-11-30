package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import lostfound.Constants;
import lostfound.service.Claims;

// The "Claims Report" tab: pick a year and month, then see claims filed by status and claimant role.
public class ClaimsReportPanel extends JPanel {

    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final JComboBox<String> monthBox = new JComboBox<>();
    private final JLabel totalLabel = new JLabel("Choose a year and month, then click Generate Report.");
    private final DefaultTableModel statusModel = readOnlyModel("Claim Status");
    private final DefaultTableModel roleModel = readOnlyModel("Claimant Role");
    private final Claims report = new Claims();

    private static DefaultTableModel readOnlyModel(String firstColumn) {
        return new DefaultTableModel(new String[] {firstColumn, "Claims"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // report tables are read-only
            }
        };
    }

    public ClaimsReportPanel() {
        setLayout(new BorderLayout(8, 8));

        int thisYear = LocalDate.now().getYear();
        for (int y = thisYear; y >= thisYear - 5; y--) {
            yearBox.addItem(y);
        }
        for (Month m : Month.values()) {
            monthBox.addItem(m.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }
        monthBox.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        JButton generateButton = new JButton("Generate Report");
        generateButton.addActionListener(e -> generate());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Year:"));
        controls.add(yearBox);
        controls.add(new JLabel("Month:"));
        controls.add(monthBox);
        controls.add(generateButton);

        totalLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        JPanel north = new JPanel(new GridLayout(2, 1));
        north.add(controls);
        north.add(totalLabel);

        JScrollPane statusPane = new JScrollPane(new JTable(statusModel));
        statusPane.setBorder(BorderFactory.createTitledBorder("By claim status"));
        JScrollPane rolePane = new JScrollPane(new JTable(roleModel));
        rolePane.setBorder(BorderFactory.createTitledBorder("By claimant role"));

        JPanel tables = new JPanel(new GridLayout(1, 2, 8, 8));
        tables.add(statusPane);
        tables.add(rolePane);

        add(north, BorderLayout.NORTH);
        add(tables, BorderLayout.CENTER);
    }

    private void generate() {
        int year = (Integer) yearBox.getSelectedItem();
        int month = monthBox.getSelectedIndex() + 1;
        try {
            Claims.Result r = report.generate(year, month);
            totalLabel.setText("Total claims filed in " + monthBox.getSelectedItem() + " " + year + ": " + r.getTotal());

            statusModel.setRowCount(0);   // clear the previous result
            statusModel.addRow(new Object[] {Constants.CLAIM_PENDING, r.getPending()});
            statusModel.addRow(new Object[] {Constants.CLAIM_APPROVED, r.getApproved()});
            statusModel.addRow(new Object[] {Constants.CLAIM_REJECTED, r.getRejected()});

            roleModel.setRowCount(0);
            roleModel.addRow(new Object[] {Constants.ROLE_STUDENT, r.getStudents()});
            roleModel.addRow(new Object[] {Constants.ROLE_FACULTY, r.getFaculty()});
            roleModel.addRow(new Object[] {Constants.ROLE_VISITOR, r.getVisitors()});
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not generate the report:\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}