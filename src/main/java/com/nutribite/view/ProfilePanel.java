package com.nutribite.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.dao.UserDAO;
import com.nutribite.model.User;
import com.nutribite.service.BMIService;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;
import com.nutribite.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Profile panel showing and allowing edits to the user's personal details.
 */
public class ProfilePanel extends JPanel {

    private final UserDAO    userDAO    = new UserDAO();
    private final BMIService bmiService = new BMIService();
    private JTextField nameField, phoneField, ageField, heightField, weightField;
    private JLabel bmiLbl, catLbl;

    public ProfilePanel() {
        setBackground(Theme.BG);
        setLayout(new GridBagLayout());
        initUI();
    }

    private void initUI() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(28, 60, 28, 60));

        JLabel title = centreLabel(" My Profile", 24, Font.BOLD, Theme.TEXT);
        FlatSVGIcon profIcon = Theme.getIcon("profile.svg", 26, 26);
        if (profIcon != null) {
            profIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(profIcon);
        }
        JLabel sub = centreLabel("Update your personal information and health metrics", 13, Font.PLAIN, Theme.MUTED);

        // Avatar (Rounded Circle)
        JLabel avatar = new JLabel(user.getName().substring(0, 1).toUpperCase(), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.ORANGE);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 32));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(72, 72));
        avatar.setMinimumSize(new Dimension(72, 72));
        avatar.setMaximumSize(new Dimension(72, 72));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        // BMI card
        Theme.CardPanel bmiCard = new Theme.CardPanel(16, false);
        bmiCard.setLayout(new FlowLayout(FlowLayout.CENTER, 24, 8));
        bmiCard.setBackground(Theme.GLASS_BG);
        bmiCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        bmiLbl = new JLabel(user.getBmiValue() > 0 ? String.format("%.1f", user.getBmiValue()) : "–");
        bmiLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        bmiLbl.setForeground(Theme.TEAL);
        catLbl = new JLabel(user.getBmiCategory() != null ? user.getBmiCategory() : "Not calculated");
        catLbl.setFont(Theme.FONT_BODY_BOLD);
        catLbl.setForeground(Theme.MUTED);
        
        JLabel bmiTag = new JLabel("BMI:");
        bmiTag.setForeground(Theme.MUTED);
        bmiTag.setFont(Theme.FONT_BODY);
        bmiCard.add(bmiTag);
        bmiCard.add(bmiLbl);
        
        JLabel dividerTag = new JLabel(" | ");
        dividerTag.setForeground(Theme.BORDER_COLOR);
        bmiCard.add(dividerTag);
        bmiCard.add(catLbl);

        // Form card
        Theme.CardPanel form = new Theme.CardPanel(16, false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Theme.GLASS_BG);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        nameField   = field(user.getName());
        phoneField  = field(user.getPhone());
        ageField    = field(String.valueOf(user.getAge()));
        heightField = field(String.valueOf((int) user.getHeightCm()));
        weightField = field(String.valueOf((int) user.getWeightKg()));

        // Email (read-only)
        JTextField emailField = field(user.getEmail());
        emailField.setEditable(false);
        emailField.setForeground(Theme.MUTED);

        addRow(form, "Full Name", nameField);
        addRow(form, "Email Address (cannot change)", emailField);
        addRow(form, "Phone Number", phoneField);

        JPanel agHwRow = new JPanel(new GridLayout(1, 3, 12, 0));
        agHwRow.setOpaque(false);
        agHwRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        JPanel ap = wrap("Age", ageField);
        JPanel hp = wrap("Height (cm)", heightField);
        JPanel wp = wrap("Weight (kg)", weightField);
        agHwRow.add(ap); agHwRow.add(hp); agHwRow.add(wp);
        form.add(agHwRow);
        form.add(Box.createVerticalStrut(20));

        JButton saveBtn = new Theme.ModernButton("SAVE CHANGES");
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        saveBtn.addActionListener(e -> saveProfile(user, saveBtn));
        form.add(saveBtn);

        // Info row
        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        infoRow.setOpaque(false);
        infoRow.add(chip("Member since: " + FormatUtil.formatDate(user.getCreatedAt())));
        infoRow.add(chip("ID: #" + user.getUserId()));
        infoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        form.add(Box.createVerticalStrut(12));
        form.add(infoRow);

        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(sub);
        content.add(Box.createVerticalStrut(16));
        content.add(avatar);
        content.add(Box.createVerticalStrut(12));
        content.add(bmiCard);
        content.add(Box.createVerticalStrut(16));
        content.add(form);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1; gbc.weighty = 1;
        add(new JScrollPane(content) {{ setBorder(null); setBackground(Theme.BG); getViewport().setBackground(Theme.BG); }}, gbc);
    }

    private void saveProfile(User user, JButton btn) {
        String name   = nameField.getText().trim();
        String phone  = phoneField.getText().trim();
        String ageStr = ageField.getText().trim();
        String hStr   = heightField.getText().trim();
        String wStr   = weightField.getText().trim();

        if (!ValidationUtil.isValidName(name))  { err("Please enter a valid name."); return; }
        if (!ValidationUtil.isValidPhone(phone)) { err("Please enter a valid phone number."); return; }
        if (!ValidationUtil.isPositiveInt(ageStr) || !ValidationUtil.isInRange(Integer.parseInt(ageStr), 5, 120))
                                                 { err("Please enter a valid age."); return; }
        if (!ValidationUtil.isPositiveDouble(hStr)) { err("Please enter a valid height."); return; }
        if (!ValidationUtil.isPositiveDouble(wStr)) { err("Please enter a valid weight."); return; }

        user.setName(name);
        user.setPhone(phone);
        user.setAge(Integer.parseInt(ageStr));
        user.setHeightCm(Double.parseDouble(hStr));
        user.setWeightKg(Double.parseDouble(wStr));

        btn.setEnabled(false);
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override protected Boolean doInBackground() { return userDAO.update(user); }
            @Override protected void done() {
                btn.setEnabled(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ProfilePanel.this, "Profile updated successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else err("Failed to update profile. Please try again.");
                } catch (Exception e) { err(e.getMessage()); }
            }
        };
        worker.execute();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JTextField field(String value) {
        JTextField tf = new JTextField(value);
        tf.setBackground(Theme.CARD_BG);
        tf.setForeground(Theme.TEXT);
        tf.setCaretColor(Theme.TEXT);
        tf.setFont(Theme.FONT_BODY);
        tf.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return tf;
    }

    private void addRow(JPanel parent, String label, JTextField field) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.MUTED);
        parent.add(l);
        parent.add(Box.createVerticalStrut(5));
        parent.add(field);
        parent.add(Box.createVerticalStrut(14));
    }

    private JPanel wrap(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JLabel chip(String text) {
        JLabel l = new JLabel("  " + text + "  ");
        l.setFont(Theme.FONT_SMALL);
        l.setForeground(Theme.MUTED);
        l.setBackground(Theme.CARD_BG);
        l.setOpaque(true);
        l.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
        return l;
    }

    private JLabel centreLabel(String t, int size, int style, Color c) {
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(c); l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private void err(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}
