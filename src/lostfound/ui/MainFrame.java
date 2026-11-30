package lostfound.ui;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Campus Lost-and-Found and Claim Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Users", new UserPanel());
        tabs.addTab("Items", new ItemPanel());
        tabs.addTab("Claims", new ClaimPanel());
        tabs.addTab("Locations", new LocationPanel());
        tabs.addTab("Staff Activity Report", new StaffActivityPanel());
        tabs.addTab("Found Items Report", new FoundItemsPanel());
        tabs.addTab("Recovery Rate Report", new RecoveryRatePanel());
        tabs.addTab("Claims Report", new ClaimsReportPanel());
        // Each teammate adds their own tab here later, e.g.:
        // tabs.addTab("Items", new ItemPanel());
        add(tabs);

        setSize(800, 500);
        setLocationRelativeTo(null);   // center on screen
    }
}