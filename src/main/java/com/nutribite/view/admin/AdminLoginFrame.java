package com.nutribite.view.admin;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.model.Admin;
import com.nutribite.service.AuthService;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;
import com.nutribite.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Admin Login Screen.
 * Provides secure admin authentication separate from user login.
 */
public class AdminLoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;
    private final AuthService authService = new AuthService();

    public AdminLoginFrame() {
        super("NutriBite – Admin Portal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG);
        header.setBorder(BorderFactory.createEmptyBorder(14, 24, 8, 24));
        
        JLabel logo = new JLabel(" NutriBite Admin");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Theme.TEXT);
        FlatSVGIcon logoIcon = Theme.getIcon("home.svg", 22, 22);
        if (logoIcon != null) {
            logoIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            logo.setIcon(logoIcon);
        }

        JButton backBtn = linkBtn("← User Login");
        backBtn.addActionListener(e -> {
            dispose();
            new com.nutribite.view.LoginFrame().setVisible(true);
        });
        header.add(logo, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        // Card (Glassmorphism with glowing orange border)
        JPanel card = new Theme.CardPanel(16, false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.GLASS_BG);
        card.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));
        ((Theme.CardPanel) card).setCustomBorderColor(new Color(Theme.ORANGE.getRed(), Theme.ORANGE.getGreen(), Theme.ORANGE.getBlue(), 100));

        JLabel shieldLbl = new JLabel("", SwingConstants.CENTER);
        shieldLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        FlatSVGIcon shieldIcon = Theme.getIcon("profile.svg", 48, 48);
        if (shieldIcon != null) {
            shieldIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            shieldLbl.setIcon(shieldIcon);
        } else {
            shieldLbl.setText("🛡️");
            shieldLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        }

        JLabel titleLbl  = centreLabel("Admin Portal", 22, Font.BOLD, Theme.ORANGE);
        JLabel subLbl    = centreLabel("Restricted access – authorised personnel only", 12, Font.PLAIN, Theme.MUTED);

        JLabel userLbl = fieldLabel("Username");
        usernameField = styledField("admin");

        JLabel passLbl = fieldLabel("Password");
        passwordField = new JPasswordField();
        styleInput(passwordField, "Enter admin password");

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginBtn = new Theme.ModernButton("ADMIN LOGIN");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.addActionListener(e -> performLogin(loginBtn));

        card.add(shieldLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(subLbl);
        card.add(Box.createVerticalStrut(28));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(6));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(loginBtn);

        JPanel centre = new JPanel(new GridBagLayout());
        centre.setBackground(Theme.BG);
        centre.add(card);

        root.add(header, BorderLayout.NORTH);
        root.add(centre, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(loginBtn);
    }

    private void performLogin(JButton btn) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!ValidationUtil.isNotBlank(username)) { errorLabel.setText("Please enter username."); return; }
        if (!ValidationUtil.isNotBlank(password))  { errorLabel.setText("Please enter password."); return; }

        btn.setEnabled(false);
        btn.setText("Verifying...");

        SwingWorker<Admin, Void> worker = new SwingWorker<>() {
            @Override protected Admin doInBackground() {
                return authService.loginAdmin(username, password);
            }
            @Override protected void done() {
                btn.setEnabled(true);
                btn.setText("ADMIN LOGIN");
                try {
                    Admin admin = get();
                    if (admin != null) {
                        SessionManager.getInstance().setCurrentAdmin(admin);
                        dispose();
                        new AdminDashboardFrame().setVisible(true);
                    } else {
                        errorLabel.setText("Invalid admin credentials. Access denied.");
                        passwordField.setText("");
                    }
                } catch (Exception ex) {
                    errorLabel.setText("Error: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private JTextField styledField(String text) {
        JTextField tf = new JTextField(text);
        styleInput(tf, "");
        return tf;
    }

    private void styleInput(JComponent c, String placeholder) {
        c.setBackground(Theme.CARD_BG);
        c.setForeground(Theme.TEXT);
        if (c instanceof JTextField tf) {
            tf.setCaretColor(Theme.TEXT);
            tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        c.setFont(Theme.FONT_BODY);
        c.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
    }

    private JLabel centreLabel(String t, int size, int style, Color color) {
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color); l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.MUTED);
        return l;
    }

    private JButton linkBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.FONT_BODY_BOLD);
        b.setForeground(Theme.ORANGE);
        b.setBackground(null); b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
