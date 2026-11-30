package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import lostfound.service.RecoveryRate;

// The "Recovery Rate Report" tab: pick a year, then see the status counts and rate per category.
public class RecoveryRatePanel extends JPanel {

    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Category", "Total Found", "Claimed", "Pending", "Unclaimed",
                          "Disposed", "Recovered (Approved)", "Recovery Rate"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // the report table is read-only
        }
    };
    private final RecoveryRate report = new RecoveryRate();

    public RecoveryRatePanel() {
        setLayout(new BorderLayout(8, 8));

        int thisYear = LocalDate.now().getYear();
        for (int y = thisYear; y >= thisYear - 5; y--) {
            yearBox.addItem(y);
        }

        JButton generateButton = new JButton("Generate Report");
        generateButton.addActionListener(e -> generate());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Year:"));
        controls.add(yearBox);
        controls.add(generateButton);

        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
    }

    private void generate() {
        int year = (Integer) yearBox.getSelectedItem();
        try {
            RecoveryRate.Result result = report.generate(year);
            tableModel.setRowCount(0);   // clear the previous result
            for (RecoveryRate.Row r : result.getByCategory()) {
                addRow(r);
            }
            addRow(result.getOverall());   // the last row is the total
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not generate the report:\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addRow(RecoveryRate.Row r) {
        Double rate = r.getRecoveryRate();
        tableModel.addRow(new Object[] {
                r.getLabel(), r.getTotalFound(), r.getClaimed(), r.getPending(),
                r.getUnclaimed(), r.getDisposed(), r.getApprovedItems(),
                rate == null ? "N/A" : String.format("%.2f%%", rate)});
    }
}