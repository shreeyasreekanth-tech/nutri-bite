package com.nutribite.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.model.User;
import com.nutribite.service.AuthService;
import com.nutribite.util.Theme;
import com.nutribite.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Registration screen for new users.
 * Collects personal details, health metrics (height/weight), and credentials.
 */
public class RegisterFrame extends JFrame {

    // ── Fields ────────────────────────────────────────────────────────────────
    private JTextField nameField, emailField, phoneField, ageField, heightField, weightField;
    private JPasswordField passwordField, confirmPassField;
    private JComboBox<String> genderCombo;
    private JLabel errorLabel;

    private final AuthService authService = new AuthService();

    public RegisterFrame() {
        super("NutriBite – Create Account");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 720);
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
        
        JLabel logo = new JLabel(" NutriBite");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Theme.TEXT);
        FlatSVGIcon logoIcon = Theme.getIcon("home.svg", 22, 22);
        if (logoIcon != null) {
            logoIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            logo.setIcon(logoIcon);
        }

        JButton backBtn = linkBtn("← Back to Login");
        backBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        header.add(logo, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        // Scrollable card (Glassmorphism)
        JPanel card = new Theme.CardPanel(16, false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.GLASS_BG);
        card.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = centreLabel("Create Your Account", 20, Font.BOLD, Theme.TEXT);
        JLabel sub   = centreLabel("Join NutriBite for personalised healthy meal recommendations", 12, Font.PLAIN, Theme.MUTED);

        // Name
        nameField    = field("Full Name", "Enter your full name");
        emailField   = field("Email Address", "e.g. hemanth@email.com");
        phoneField   = field("Phone Number", "10-digit mobile number");

        // Age + Gender row
        JPanel agGender = new JPanel(new GridLayout(1, 2, 12, 0));
        agGender.setOpaque(false);
        agGender.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JPanel agePanel = new JPanel(new BorderLayout(0, 6));
        agePanel.setOpaque(false);
        agePanel.add(fLabel("Age"), BorderLayout.NORTH);
        ageField = new JTextField();
        styleInput(ageField, "e.g. 20");
        agePanel.add(ageField, BorderLayout.CENTER);

        JPanel genderPanel = new JPanel(new BorderLayout(0, 6));
        genderPanel.setOpaque(false);
        genderPanel.add(fLabel("Gender"), BorderLayout.NORTH);
        genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderCombo.setBackground(Theme.CARD_BG);
        genderCombo.setForeground(Theme.TEXT);
        genderCombo.setFont(Theme.FONT_BODY);
        genderPanel.add(genderCombo, BorderLayout.CENTER);

        agGender.add(agePanel);
        agGender.add(genderPanel);

        // Height + Weight row
        JPanel hwPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        hwPanel.setOpaque(false);
        hwPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JPanel hPanel = new JPanel(new BorderLayout(0, 6));
        hPanel.setOpaque(false);
        hPanel.add(fLabel("Height (cm)"), BorderLayout.NORTH);
        heightField = new JTextField();
        styleInput(heightField, "e.g. 170");
        hPanel.add(heightField, BorderLayout.CENTER);

        JPanel wPanel = new JPanel(new BorderLayout(0, 6));
        wPanel.setOpaque(false);
        wPanel.add(fLabel("Weight (kg)"), BorderLayout.NORTH);
        weightField = new JTextField();
        styleInput(weightField, "e.g. 65");
        wPanel.add(weightField, BorderLayout.CENTER);

        hwPanel.add(hPanel);
        hwPanel.add(wPanel);

        // Password
        passwordField     = new JPasswordField();
        confirmPassField  = new JPasswordField();
        styleInput(passwordField,    "Min 8 chars, 1 uppercase, 1 digit");
        styleInput(confirmPassField, "Re-enter your password");

        // Error
        errorLabel = new JLabel(" ");
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Submit
        JButton submitBtn = new Theme.ModernButton("CREATE ACCOUNT");
        submitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitBtn.addActionListener(e -> performRegister(submitBtn));

        // Assemble card
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(24));
        addLabeledField(card, "Full Name", nameField);
        addLabeledField(card, "Email Address", emailField);
        addLabeledField(card, "Phone Number", phoneField);
        card.add(Box.createVerticalStrut(12));
        card.add(agGender);
        card.add(Box.createVerticalStrut(12));
        card.add(hwPanel);
        card.add(Box.createVerticalStrut(12));
        addLabeledField(card, "Password", passwordField);
        addLabeledField(card, "Confirm Password", confirmPassField);
        card.add(Box.createVerticalStrut(6));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(submitBtn);

        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(null);
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel centre = new JPanel(new GridBagLayout());
        centre.setBackground(Theme.BG);
        centre.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        centre.add(scroll, gbc);

        root.add(header, BorderLayout.NORTH);
        root.add(centre, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void performRegister(JButton btn) {
        errorLabel.setText(" ");

        // Collect values
        String name     = nameField.getText().trim();
        String email    = emailField.getText().trim();
        String phone    = phoneField.getText().trim();
        String ageStr   = ageField.getText().trim();
        String gender   = (String) genderCombo.getSelectedItem();
        String heightStr = heightField.getText().trim();
        String weightStr = weightField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm  = new String(confirmPassField.getPassword());

        // Validate
        if (!ValidationUtil.isValidName(name))         { errorLabel.setText("Please enter a valid full name (letters only)."); return; }
        if (!ValidationUtil.isValidEmail(email))        { errorLabel.setText("Please enter a valid email address."); return; }
        if (!ValidationUtil.isValidPhone(phone))        { errorLabel.setText("Please enter a valid 10-digit phone number."); return; }
        if (!ValidationUtil.isPositiveInt(ageStr) || !ValidationUtil.isInRange(Integer.parseInt(ageStr), 5, 120))
                                                        { errorLabel.setText("Please enter a valid age (5–120)."); return; }
        if (!ValidationUtil.isPositiveDouble(heightStr)) { errorLabel.setText("Please enter a valid height in cm."); return; }
        if (!ValidationUtil.isPositiveDouble(weightStr)) { errorLabel.setText("Please enter a valid weight in kg."); return; }
        if (!ValidationUtil.isValidPassword(password)) { errorLabel.setText("Password must be 8+ chars with 1 uppercase and 1 digit."); return; }
        if (!ValidationUtil.passwordsMatch(password, confirm)) { errorLabel.setText("Passwords do not match."); return; }

        btn.setEnabled(false);
        btn.setText("Creating account...");

        User user = new User(name, email, phone, password,
            Integer.parseInt(ageStr), gender,
            Double.parseDouble(heightStr),
            Double.parseDouble(weightStr));

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            String errorMsg = null;
            @Override
            protected Boolean doInBackground() {
                try {
                    return authService.registerUser(user);
                } catch (IllegalArgumentException e) {
                    errorMsg = e.getMessage();
                    return false;
                }
            }
            @Override
            protected void done() {
                btn.setEnabled(true);
                btn.setText("CREATE ACCOUNT");
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(RegisterFrame.this,
                            "Account created successfully!\nYou can now log in.",
                            "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        new LoginFrame().setVisible(true);
                    } else {
                        errorLabel.setText(errorMsg != null ? errorMsg : "Registration failed. Please try again.");
                    }
                } catch (Exception ex) {
                    errorLabel.setText("Error: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    // ── UI Helpers ────────────────────────────────────────────────────────────

    private JTextField field(String labelText, String placeholder) {
        JTextField tf = new JTextField();
        styleInput(tf, placeholder);
        return tf;
    }

    private void styleInput(JComponent comp, String placeholder) {
        comp.setBackground(Theme.CARD_BG);
        comp.setForeground(Theme.TEXT);
        if (comp instanceof JTextField tf) tf.setCaretColor(Theme.TEXT);
        comp.setFont(Theme.FONT_BODY);
        comp.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(9, 12, 9, 12)
        ));
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (comp instanceof JTextField tf)
            tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
    }

    private void addLabeledField(JPanel parent, String label, JComponent field) {
        JLabel lbl = fLabel(label);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(5));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(field);
        parent.add(Box.createVerticalStrut(12));
    }

    private JLabel fLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel centreLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JButton linkBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.FONT_BODY_BOLD);
        b.setForeground(Theme.ORANGE);
        b.setBackground(null);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
