package com.nutribite;

import com.formdev.flatlaf.FlatDarkLaf;
import com.nutribite.config.DatabaseConnection;
import com.nutribite.view.SplashScreen;

import javax.swing.*;
import java.awt.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * NutriBite – Smart Healthy Food Ordering System
 * Entry point of the application.
 *
 * @author NutriBite Team
 * @version 1.0.0
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        // Apply FlatLaf Dark theme before any UI component is created
        setupLookAndFeel();

        // Launch Splash Screen on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                SplashScreen splash = new SplashScreen();
                splash.setVisible(true);
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to launch application", e);
                JOptionPane.showMessageDialog(
                    null,
                    "Failed to start NutriBite:\n" + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }

    /**
     * Configures the FlatLaf dark look and feel with NutriBite's custom theme.
     */
    private static void setupLookAndFeel() {
        try {
            FlatDarkLaf.setup();

            // Global UI properties
            UIManager.put("Component.arc", 12);
            UIManager.put("Button.arc", 12);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Component.focusWidth", 2);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.trackArc", 999);

            // General Color overrides
            UIManager.put("Panel.background", new Color(18, 18, 18));
            UIManager.put("Background", new Color(18, 18, 18));
            UIManager.put("control", new Color(18, 18, 18));
            UIManager.put("text", new Color(245, 245, 245));

            // Button style overrides
            UIManager.put("Button.background", new Color(255, 107, 53)); // Orange
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("Button.hoverBackground", new Color(255, 128, 80));
            UIManager.put("Button.pressedBackground", new Color(230, 90, 35));
            UIManager.put("Button.focusedBorderColor", new Color(255, 107, 53, 100));

            // Text Fields, Password Fields, Combo Boxes
            UIManager.put("TextField.background", new Color(30, 30, 30));
            UIManager.put("TextField.foreground", new Color(245, 245, 245));
            UIManager.put("TextField.placeholderForeground", new Color(120, 120, 120));
            UIManager.put("TextField.focusedBorderColor", new Color(255, 107, 53));
            UIManager.put("TextField.borderColor", new Color(255, 255, 255, 20));

            UIManager.put("PasswordField.background", new Color(30, 30, 30));
            UIManager.put("PasswordField.foreground", new Color(245, 245, 245));
            UIManager.put("PasswordField.focusedBorderColor", new Color(255, 107, 53));
            UIManager.put("PasswordField.borderColor", new Color(255, 255, 255, 20));

            UIManager.put("ComboBox.background", new Color(30, 30, 30));
            UIManager.put("ComboBox.foreground", new Color(245, 245, 245));
            UIManager.put("ComboBox.focusedBorderColor", new Color(255, 107, 53));

            // Checkboxes
            UIManager.put("CheckBox.background", new Color(18, 18, 18));
            UIManager.put("CheckBox.foreground", new Color(245, 245, 245));

            // Tables
            UIManager.put("Table.background", new Color(30, 30, 30));
            UIManager.put("Table.foreground", new Color(245, 245, 245));
            UIManager.put("Table.gridColor", new Color(255, 255, 255, 15));
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.rowHeight", 36);
            UIManager.put("Table.selectionBackground", new Color(255, 107, 53, 50));
            UIManager.put("Table.selectionForeground", Color.WHITE);

            UIManager.put("TableHeader.background", new Color(255, 107, 53));
            UIManager.put("TableHeader.foreground", Color.WHITE);
            UIManager.put("TableHeader.separatorColor", new Color(255, 107, 53));

            // Scrollbars
            UIManager.put("ScrollBar.thumb", new Color(255, 255, 255, 30));
            UIManager.put("ScrollBar.thumbHover", new Color(255, 255, 255, 50));

            // TabbedPane
            UIManager.put("TabbedPane.background", new Color(18, 18, 18));
            UIManager.put("TabbedPane.selectedBackground", new Color(30, 30, 30));
            UIManager.put("TabbedPane.foreground", new Color(160, 160, 160));
            UIManager.put("TabbedPane.selectedForeground", Color.WHITE);

            // Fonts
            Font defaultFont = new Font("Segoe UI", Font.PLAIN, 13);
            UIManager.put("defaultFont", defaultFont);

        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "FlatLaf setup failed, using system L&F", e);
            // Fallback to system look and feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                // Use default
            }
        }
    }
}
