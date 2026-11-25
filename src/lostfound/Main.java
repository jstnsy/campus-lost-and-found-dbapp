package lostfound;

import javax.swing.SwingUtilities;

import lostfound.ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}