package com.nutribite.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.model.User;
import com.nutribite.service.AuthService;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;
import com.nutribite.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Login screen for regular users.
 * Provides navigation to the registration screen and admin login.
 */
public class LoginFrame extends JFrame {

    // ── Components ────────────────────────────────────────────────────────────
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginBtn;
    private JLabel errorLabel;

    private final AuthService authService = new AuthService();

    public LoginFrame() {
        super("NutriBite – Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 580);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        // ── Header bar ───────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 8, 24));

        JLabel logo = new JLabel(" NutriBite");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Theme.TEXT);
        FlatSVGIcon logoIcon = Theme.getIcon("home.svg", 22, 22);
        if (logoIcon != null) {
            logoIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            logo.setIcon(logoIcon);
        }

        JButton adminBtn = createLinkButton("Admin Login");
        adminBtn.addActionListener(e -> openAdminLogin());

        header.add(logo, BorderLayout.WEST);
        header.add(adminBtn, BorderLayout.EAST);

        // ── Card panel (Glassmorphism) ───────────────────────────────────────
        JPanel card = new Theme.CardPanel(16, false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.GLASS_BG);
        card.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setMaximumSize(new Dimension(380, 480));

        // Title
        JLabel titleLbl = centreLabel("Welcome Back! 👋", 22, Font.BOLD, Theme.TEXT);
        JLabel subLbl   = centreLabel("Sign in to your NutriBite account", 13, Font.PLAIN, Theme.MUTED);

        // Email
        JLabel emailLbl = fieldLabel("Email Address");
        emailField = styledTextField("Enter your email");
        FlatSVGIcon emailIcon = Theme.getIcon("profile.svg", 16, 16);
        if (emailIcon != null) {
            emailIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.MUTED));
            emailField.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, emailIcon);
        }

        // Password
        JLabel passLbl = fieldLabel("Password");
        passwordField = new JPasswordField();
        styleField(passwordField, "Enter your password");
        FlatSVGIcon lockIcon = Theme.getIcon("logout.svg", 16, 16);
        if (lockIcon != null) {
            lockIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.MUTED));
            passwordField.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, lockIcon);
        }

        // Show/Hide password
        JCheckBox showPass = new JCheckBox("Show password");
        showPass.setBackground(Theme.GLASS_BG);
        showPass.setOpaque(false);
        showPass.setForeground(Theme.MUTED);
        showPass.setFont(Theme.FONT_SMALL);
        showPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPass.addActionListener(e ->
            passwordField.setEchoChar(showPass.isSelected() ? 0 : '●')
        );

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Login button
        loginBtn = new Theme.ModernButton("LOGIN");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> performLogin());

        // Register link
        JPanel regPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        regPanel.setOpaque(false);
        regPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        regPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel regLbl = new JLabel("Don't have an account?");
        regLbl.setForeground(Theme.MUTED);
        regLbl.setFont(Theme.FONT_BODY);
        JButton regBtn = createLinkButton("Register Now");
        regBtn.addActionListener(e -> openRegister());
        regPanel.add(regLbl);
        regPanel.add(regBtn);

        // Assemble card
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(subLbl);
        card.add(Box.createVerticalStrut(28));
        card.add(emailLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(emailField);
        card.add(Box.createVerticalStrut(16));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(4));
        card.add(showPass);
        card.add(Box.createVerticalStrut(6));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(20));
        card.add(regPanel);

        // Centre the card
        JPanel centre = new JPanel(new GridBagLayout());
        centre.setBackground(Theme.BG);
        centre.add(card);

        root.add(header, BorderLayout.NORTH);
        root.add(centre, BorderLayout.CENTER);
        setContentPane(root);

        // Enter key triggers login
        getRootPane().setDefaultButton(loginBtn);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void performLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        errorLabel.setText(" ");

        if (!ValidationUtil.isValidEmail(email)) {
            showError("Please enter a valid email address.");
            return;
        }
        if (!ValidationUtil.isNotBlank(password)) {
            showError("Please enter your password.");
            return;
        }

        loginBtn.setEnabled(false);
        loginBtn.setText("Logging in...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() {
                return authService.loginUser(email, password);
            }

            @Override
            protected void done() {
                loginBtn.setEnabled(true);
                loginBtn.setText("LOGIN");
                try {
                    User user = get();
                    if (user != null) {
                        SessionManager.getInstance().setCurrentUser(user);
                        dispose();
                        new DashboardFrame().setVisible(true);
                    } else {
                        showError("Invalid email or password. Please try again.");
                        passwordField.setText("");
                    }
                } catch (Exception ex) {
                    showError("Login error: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void openRegister() {
        dispose();
        new RegisterFrame().setVisible(true);
    }

    private void openAdminLogin() {
        dispose();
        new com.nutribite.view.admin.AdminLoginFrame().setVisible(true);
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }

    // ── UI Helpers ────────────────────────────────────────────────────────────

    private JLabel centreLabel(String text, int size, int style, Color color) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", style, size));
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField styledTextField(String placeholder) {
        JTextField tf = new JTextField();
        styleField(tf, placeholder);
        return tf;
    }

    private void styleField(JComponent field, String placeholder) {
        field.setBackground(Theme.CARD_BG);
        field.setForeground(Theme.TEXT);
        if (field instanceof JTextField tf) tf.setCaretColor(Theme.TEXT);
        if (field instanceof JPasswordField pf) pf.setCaretColor(Theme.TEXT);
        field.setFont(Theme.FONT_BODY);
        field.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (field instanceof JTextField tf) {
            tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
    }

    private JButton createLinkButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(Theme.ORANGE);
        btn.setBackground(null);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
