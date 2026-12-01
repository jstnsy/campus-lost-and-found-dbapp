package lostfound.ui;

import java.awt.Component;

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

        // Reload a record tab each time it is opened, so it never shows stale data
        // (for example, an item's status after a claim was approved)
        tabs.addChangeListener(e -> {
            Component tab = tabs.getSelectedComponent();
            if (tab instanceof UserPanel) {
                ((UserPanel) tab).refresh();
            } else if (tab instanceof ItemPanel) {
                ((ItemPanel) tab).refresh();
            } else if (tab instanceof ClaimPanel) {
                ((ClaimPanel) tab).refresh();
            } else if (tab instanceof LocationPanel) {
                ((LocationPanel) tab).refresh();
            }
        });

        add(tabs);
        setSize(1100, 650);
        setLocationRelativeTo(null);   // center on screen
    }
}