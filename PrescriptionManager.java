package com.mycompany.prescriptionmanager;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Starts the application. This is the main class. */
public class PrescriptionManager {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());  // native look on Mac/Windows
        } catch (Exception ignored) {
            // if it fails, Java's default look is used
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
