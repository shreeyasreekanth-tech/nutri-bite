package com.nutribite.view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.config.DatabaseConnection;
import com.nutribite.util.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Splash Screen shown on application startup.
 * Displays a progress bar animation, then transitions to the Login screen.
 */
public class SplashScreen extends JWindow {

    private JProgressBar progressBar;
    private JLabel statusLabel;

    public SplashScreen() {
        setSize(480, 300);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        // Main panel
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG);
        panel.setBorder(BorderFactory.createLineBorder(Theme.ORANGE, 1));

        // ── Centre: Logo + Title ───────────────────────────────────────────────
        JPanel centrePanel = new JPanel();
        centrePanel.setLayout(new BoxLayout(centrePanel, BoxLayout.Y_AXIS));
        centrePanel.setBackground(Theme.BG);
        centrePanel.setBorder(BorderFactory.createEmptyBorder(40, 30, 20, 30));

        JLabel emojiLabel = new JLabel("", SwingConstants.CENTER);
        FlatSVGIcon logoIcon = Theme.getIcon("home.svg", 64, 64);
        if (logoIcon != null) {
            logoIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            emojiLabel.setIcon(logoIcon);
        } else {
            emojiLabel.setText("🥗");
            emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 56));
        }
        emojiLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("NutriBite", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Smart Healthy Food Ordering System", SwingConstants.CENTER);
        subLabel.setFont(Theme.FONT_BODY);
        subLabel.setForeground(Theme.MUTED);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centrePanel.add(emojiLabel);
        centrePanel.add(Box.createVerticalStrut(12));
        centrePanel.add(titleLabel);
        centrePanel.add(Box.createVerticalStrut(4));
        centrePanel.add(subLabel);

        // ── Bottom: Progress bar + status ─────────────────────────────────────
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 6));
        bottomPanel.setBackground(Theme.BG);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));

        statusLabel = new JLabel("Initializing...", SwingConstants.CENTER);
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.MUTED);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setPreferredSize(new Dimension(400, 6));
        progressBar.setBackground(Theme.CARD_BG);
        progressBar.setForeground(Theme.TEAL);
        progressBar.setBorderPainted(false);

        JLabel versionLabel = new JLabel("Version 1.0.0", SwingConstants.RIGHT);
        versionLabel.setFont(Theme.FONT_SMALL);
        versionLabel.setForeground(Theme.MUTED);

        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(progressBar, BorderLayout.CENTER);
        bottomPanel.add(versionLabel, BorderLayout.SOUTH);

        panel.add(centrePanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(panel);

        // ── Start the loading animation ────────────────────────────────────────
        startLoading();
    }

    private void startLoading() {
        String[] steps = {
            "Loading resources...",
            "Connecting to database...",
            "Verifying connection...",
            "Setting up application...",
            "Ready!"
        };
        int[] progress = {20, 45, 65, 85, 100};

        Timer timer = new Timer(450, null);
        final int[] step = {0};

        timer.addActionListener(e -> {
            if (step[0] < steps.length) {
                statusLabel.setText(steps[step[0]]);
                progressBar.setValue(progress[step[0]]);

                // Attempt DB connection on step 1
                if (step[0] == 1) {
                    try {
                        DatabaseConnection.getInstance();
                    } catch (Exception ex) {
                        timer.stop();
                        dispose();
                        JOptionPane.showMessageDialog(null,
                            "Cannot connect to the database.\n\n" +
                            "Please ensure MySQL is running and the database 'nutribite_db' exists.\n\n" +
                            "Error: " + ex.getMessage(),
                            "Database Connection Error",
                            JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    }
                }
                step[0]++;
            } else {
                timer.stop();
                dispose();
                SwingUtilities.invokeLater(() -> {
                    LoginFrame login = new LoginFrame();
                    login.setVisible(true);
                });
            }
        });
        timer.start();
    }
}
