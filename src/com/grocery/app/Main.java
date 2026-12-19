package com.grocery.app;

import com.grocery.app.view.Homepage;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            //
        }
        SwingUtilities.invokeLater(() -> new Homepage().setVisible(true));
    }
}