package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import lostfound.service.StaffActivity;

public class StaffActivityPanel extends JPanel {

    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final JComboBox<String> monthBox = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Staff", "Approved", "Rejected", "Total Processed"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // the report table is read-only
        }
    };
    private final StaffActivity report = new StaffActivity();

    public StaffActivityPanel() {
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

        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
    }

    private void generate() {
        int year = (Integer) yearBox.getSelectedItem();
        int month = monthBox.getSelectedIndex() + 1;
        try {
            List<StaffActivity.Row> rows = report.generate(year, month);
            tableModel.setRowCount(0);   // clear the previous result
            for (StaffActivity.Row r : rows) {
                tableModel.addRow(new Object[] {
                        r.getStaffName(), r.getApproved(), r.getRejected(), r.getTotalProcessed()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not generate the report:\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}