package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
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

import lostfound.service.FoundItems;

// The "Found Items Report" tab: pick a year and month, then see the totals.
public class FoundItemsPanel extends JPanel {

    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final JComboBox<String> monthBox = new JComboBox<>();
    private final JLabel totalLabel = new JLabel("Choose a year and month, then click Generate Report.");
    private final DefaultTableModel categoryModel = readOnlyModel("Category");
    private final DefaultTableModel buildingModel = readOnlyModel("Building");
    private final FoundItems report = new FoundItems();

    private static DefaultTableModel readOnlyModel(String firstColumn) {
        return new DefaultTableModel(new String[] {firstColumn, "Items Found"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // report tables are read-only
            }
        };
    }

    public FoundItemsPanel() {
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

        JScrollPane categoryPane = new JScrollPane(new JTable(categoryModel));
        categoryPane.setBorder(BorderFactory.createTitledBorder("By category"));
        JScrollPane buildingPane = new JScrollPane(new JTable(buildingModel));
        buildingPane.setBorder(BorderFactory.createTitledBorder("By building (where items are most often found)"));

        JPanel tables = new JPanel(new GridLayout(1, 2, 8, 8));
        tables.add(categoryPane);
        tables.add(buildingPane);

        add(north, BorderLayout.NORTH);
        add(tables, BorderLayout.CENTER);
    }

    private void generate() {
        int year = (Integer) yearBox.getSelectedItem();
        int month = monthBox.getSelectedIndex() + 1;
        try {
            FoundItems.Result r = report.generate(year, month);
            totalLabel.setText("Total items found in " + monthBox.getSelectedItem() + " " + year + ": " + r.getTotal());
            fill(categoryModel, r.getByCategory());
            fill(buildingModel, r.getByBuilding());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not generate the report:\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fill(DefaultTableModel model, List<FoundItems.CountRow> rows) {
        model.setRowCount(0);   // clear the previous result
        for (FoundItems.CountRow r : rows) {
            model.addRow(new Object[] {r.getLabel(), r.getCount()});
        }
    }
}