package com.rajarata.bank;

import com.formdev.flatlaf.FlatDarkLaf;
import com.rajarata.bank.ui.LoginFrame;
import javax.swing.*;

/**
 * Rajarata Digital Bank — Application Entry Point
 */
public class RajarataDigitalBankSys {

    public static void main(String[] args) {
        // Apply FlatDark look and feel with rounded corners
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
            UIManager.put("Component.arc", 8);
            UIManager.put("Button.arc", 8);
            UIManager.put("TextComponent.arc", 6);
        } catch (Exception ex) {
            System.err.println("FlatLaf not available, using default LAF.");
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
