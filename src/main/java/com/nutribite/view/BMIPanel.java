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
 * BMI Calculator panel.
 * Calculates BMI, shows health category with colour indicator, and links to recommendations.
 */
public class BMIPanel extends JPanel {

    private JTextField heightField, weightField;
    private JLabel bmiValueLbl, categoryLbl, adviceLbl, caloriesLbl;
    private Theme.CardPanel resultCard;
    private JButton viewRecsBtn;

    private final BMIService bmiService = new BMIService();
    private final UserDAO userDAO = new UserDAO();
    private final DashboardFrame parent;

    public BMIPanel(DashboardFrame parent) {
        this.parent = parent;
        setBackground(Theme.BG);
        setLayout(new GridBagLayout());
        initUI();
    }

    private void initUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.BG);
        content.setBorder(BorderFactory.createEmptyBorder(28, 80, 28, 80));
        content.setMaximumSize(new Dimension(600, Integer.MAX_VALUE));

        // Title
        JLabel title = centreLabel(" BMI Calculator", 24, Font.BOLD, Theme.TEXT);
        FlatSVGIcon bmiIcon = Theme.getIcon("bmi.svg", 26, 26);
        if (bmiIcon != null) {
            bmiIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(bmiIcon);
        }
        JLabel sub = centreLabel("Know your health status and get personalised meal recommendations", 13, Font.PLAIN, Theme.MUTED);

        // Input card
        Theme.CardPanel inputCard = new Theme.CardPanel(16, false);
        inputCard.setLayout(new BoxLayout(inputCard, BoxLayout.Y_AXIS));
        inputCard.setBackground(Theme.GLASS_BG);
        inputCard.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Pre-fill from user profile
        User user = SessionManager.getInstance().getCurrentUser();
        String defH = user != null && user.getHeightCm() > 0 ? String.valueOf((int) user.getHeightCm()) : "";
        String defW = user != null && user.getWeightKg() > 0 ? String.valueOf((int) user.getWeightKg()) : "";

        JPanel hRow = new JPanel(new GridLayout(1, 2, 16, 0));
        hRow.setOpaque(false);
        hRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        JPanel hPanel = new JPanel(new BorderLayout(0, 6));
        hPanel.setOpaque(false);
        hPanel.add(fLabel("Height (cm)"), BorderLayout.NORTH);
        heightField = styledField(defH, "e.g. 170");
        hPanel.add(heightField, BorderLayout.CENTER);

        JPanel wPanel = new JPanel(new BorderLayout(0, 6));
        wPanel.setOpaque(false);
        wPanel.add(fLabel("Weight (kg)"), BorderLayout.NORTH);
        weightField = styledField(defW, "e.g. 65");
        wPanel.add(weightField, BorderLayout.CENTER);

        hRow.add(hPanel);
        hRow.add(wPanel);

        JButton calcBtn = new Theme.ModernButton("CALCULATE MY BMI");
        calcBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        calcBtn.addActionListener(e -> calculateBMI());

        inputCard.add(centreLabel("Enter Your Measurements", 16, Font.BOLD, Theme.TEXT));
        inputCard.add(Box.createVerticalStrut(20));
        inputCard.add(hRow);
        inputCard.add(Box.createVerticalStrut(20));
        inputCard.add(calcBtn);

        // Result card (hidden initially)
        resultCard = buildResultCard();
        resultCard.setVisible(false);

        // BMI Scale visual
        JPanel scale = buildBMIScale();
        scale.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        content.add(title);
        content.add(Box.createVerticalStrut(6));
        content.add(sub);
        content.add(Box.createVerticalStrut(24));
        content.add(inputCard);
        content.add(Box.createVerticalStrut(16));
        content.add(resultCard);
        content.add(Box.createVerticalStrut(16));
        content.add(scale);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1; gbc.weighty = 1;
        add(new JScrollPane(content) {{ setBorder(null); setBackground(Theme.BG); getViewport().setBackground(Theme.BG); }}, gbc);
    }

    private void calculateBMI() {
        String hStr = heightField.getText().trim();
        String wStr = weightField.getText().trim();

        if (!ValidationUtil.isPositiveDouble(hStr)) {
            showErr("Please enter a valid height in cm (e.g. 170).");
            return;
        }
        if (!ValidationUtil.isPositiveDouble(wStr)) {
            showErr("Please enter a valid weight in kg (e.g. 65).");
            return;
        }

        double height = Double.parseDouble(hStr);
        double weight = Double.parseDouble(wStr);

        try {
            double bmi      = bmiService.calculateBMI(height, weight);
            String category = bmiService.getBMICategory(bmi);
            Color  color    = bmiService.getCategoryColor(category);
            String advice   = bmiService.getHealthAdvice(category);
            int[]  calRange = bmiService.getCalorieRange(category);
            String emoji    = bmiService.getCategoryEmoji(category);

            // Update result labels
            bmiValueLbl.setText(String.format("%.1f", bmi));
            bmiValueLbl.setForeground(color);
            categoryLbl.setText(emoji + "  " + category);
            categoryLbl.setForeground(color);
            adviceLbl.setText("<html>" + advice + "</html>");
            caloriesLbl.setText("Daily Calorie Goal: " + calRange[0] + " – " + calRange[1] + " kcal");
            resultCard.setCustomBorderColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
            resultCard.setVisible(true);

            // Save to DB and session
            int userId = SessionManager.getInstance().getCurrentUserId();
            if (userId > 0) {
                userDAO.updateBMI(userId, bmi, category);
                User u = SessionManager.getInstance().getCurrentUser();
                if (u != null) { u.setBmiValue(bmi); u.setBmiCategory(category); }
            }

            revalidate(); repaint();
        } catch (IllegalArgumentException ex) {
            showErr(ex.getMessage());
        }
    }

    private Theme.CardPanel buildResultCard() {
        Theme.CardPanel card = new Theme.CardPanel(16, false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.GLASS_BG);
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel resultTitle = centreLabel("Your BMI Result", 14, Font.BOLD, Theme.MUTED);
        bmiValueLbl  = centreLabel("–", 52, Font.BOLD, Theme.ORANGE);
        categoryLbl  = centreLabel("–", 18, Font.BOLD, Theme.TEXT);
        adviceLbl    = new JLabel("");
        adviceLbl.setFont(Theme.FONT_BODY);
        adviceLbl.setForeground(Theme.MUTED);
        adviceLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        caloriesLbl  = centreLabel("", 13, Font.PLAIN, Theme.TEAL);

        viewRecsBtn  = new Theme.ModernButton("View Recommended Foods");
        viewRecsBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        viewRecsBtn.addActionListener(e -> parent.refresh("Recommended"));

        card.add(resultTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(bmiValueLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(categoryLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(adviceLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(caloriesLbl);
        card.add(Box.createVerticalStrut(16));
        card.add(viewRecsBtn);
        return card;
    }

    private JPanel buildBMIScale() {
        JPanel scale = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int barH = 12, barY = h / 2 - barH / 2;
                // Underweight
                g2.setColor(new Color(33, 150, 243));
                g2.fillRoundRect(0, barY, w/4, barH, 6, 6);
                // Normal
                g2.setColor(new Color(76, 175, 80));
                g2.fillRect(w/4, barY, w/4, barH);
                // Overweight
                g2.setColor(new Color(255, 152, 0));
                g2.fillRect(w/2, barY, w/4, barH);
                // Obese
                g2.setColor(new Color(244, 67, 54));
                g2.fillRoundRect(3*w/4, barY, w/4, barH, 6, 6);
                // Labels
                g2.setFont(Theme.FONT_SMALL_BOLD);
                g2.setColor(Theme.MUTED);
                g2.drawString("<18.5 Under", 2, barY - 4);
                g2.drawString("18.5–25 Normal", w/4 + 4, barY - 4);
                g2.drawString("25–30 Over", w/2 + 4, barY - 4);
                g2.drawString("≥30 Obese", 3*w/4 + 4, barY - 4);
            }
        };
        scale.setBackground(Theme.BG);
        return scale;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JLabel centreLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JLabel fLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.MUTED);
        return l;
    }

    private JTextField styledField(String text, String placeholder) {
        JTextField tf = new JTextField(text);
        tf.setBackground(Theme.CARD_BG);
        tf.setForeground(Theme.TEXT);
        tf.setCaretColor(Theme.TEXT);
        tf.setFont(Theme.FONT_BODY);
        tf.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(9, 12, 9, 12)
        ));
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return tf;
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.WARNING_MESSAGE);
    }
}
