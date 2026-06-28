package com.nutribite.view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.dao.CartDAO;
import com.nutribite.model.Food;
import com.nutribite.service.RecommendationEngine;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 * Panel displaying food items recommended based on the user's BMI category.
 */
public class RecommendedFoodPanel extends JPanel {

    private final RecommendationEngine engine = new RecommendationEngine();
    private final CartDAO cartDAO = new CartDAO();

    public RecommendedFoodPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        String bmiCategory = null;
        if (SessionManager.getInstance().getCurrentUser() != null) {
            bmiCategory = SessionManager.getInstance().getCurrentUser().getBmiCategory();
        }

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JLabel title = new JLabel(" Recommended for You");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        FlatSVGIcon starIcon = Theme.getIcon("star.svg", 22, 22);
        if (starIcon != null) {
            starIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(starIcon);
        }

        String tip = engine.getRecommendationTip(bmiCategory);
        JLabel tipLbl = new JLabel("<html>" + tip + "</html>");
        tipLbl.setFont(Theme.FONT_BODY);
        tipLbl.setForeground(Theme.MUTED);
        tipLbl.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        if (bmiCategory != null) {
            JLabel catBadge = new JLabel("  BMI Category: " + bmiCategory + "  ");
            catBadge.setFont(Theme.FONT_BODY_BOLD);
            catBadge.setForeground(Color.WHITE);
            catBadge.setBackground(Theme.TEAL);
            catBadge.setOpaque(true);
            catBadge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            header.add(catBadge, BorderLayout.EAST);
        } else {
            JLabel noBmi = new JLabel("  ⚠️ Calculate your BMI to get personalised recommendations  ");
            noBmi.setFont(Theme.FONT_BODY_BOLD);
            noBmi.setForeground(Theme.ORANGE);
            header.add(noBmi, BorderLayout.EAST);
        }

        header.add(title, BorderLayout.NORTH);
        header.add(tipLbl, BorderLayout.CENTER);

        // Load items
        String finalCategory = bmiCategory;
        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 20, 20));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        SwingWorker<List<Food>, Void> worker = new SwingWorker<>() {
            @Override protected List<Food> doInBackground() {
                return engine.recommendByCategory(finalCategory);
            }
            @Override protected void done() {
                try {
                    List<Food> foods = get();
                    for (Food f : foods) gridPanel.add(buildCard(f));
                } catch (Exception e) {
                    gridPanel.add(new JLabel("Error loading recommendations."));
                }
                gridPanel.revalidate();
                gridPanel.repaint();
            }
        };
        worker.execute();

        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(null);
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildCard(Food food) {
        Theme.CardPanel card = new Theme.CardPanel(16, true);
        card.setLayout(new BorderLayout(0, 0));
        card.setBackground(Theme.GLASS_BG);
        card.setCustomBorderColor(new Color(Theme.ORANGE.getRed(), Theme.ORANGE.getGreen(), Theme.ORANGE.getBlue(), 40));

        // Real Food Image
        ImageIcon imgIcon = Theme.loadImage(food.getImagePath(), 280, 140);
        Theme.ImagePanel imgPanel = new Theme.ImagePanel(imgIcon != null ? imgIcon.getImage() : null, 16);
        imgPanel.setPreferredSize(new Dimension(0, 140));
        imgPanel.setLayout(new BorderLayout());

        // Overlay Recommended badge
        JPanel overlayTop = new JPanel(new BorderLayout());
        overlayTop.setOpaque(false);
        overlayTop.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));

        JLabel badge = new JLabel("  ★ Recommended  ");
        badge.setFont(Theme.FONT_SMALL_BOLD);
        badge.setForeground(Color.WHITE);
        badge.setBackground(Theme.ORANGE);
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        overlayTop.add(badge, BorderLayout.WEST);
        imgPanel.add(overlayTop, BorderLayout.NORTH);

        // Info panel
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel nameL = new JLabel(FormatUtil.truncate(food.getName(), 24));
        nameL.setFont(Theme.FONT_SUBTITLE);
        nameL.setForeground(Theme.TEXT);

        JLabel catL = new JLabel(food.getCategory());
        catL.setFont(Theme.FONT_SMALL_BOLD);
        catL.setForeground(Theme.TEAL);

        JLabel calL = new JLabel("🔥 " + food.getCalories() + " kcal  |  P: " +
            food.getProteinG() + "g  C: " + food.getCarbsG() + "g");
        calL.setFont(Theme.FONT_SMALL);
        calL.setForeground(Theme.MUTED);

        // Price & Button row
        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setOpaque(false);
        bottomRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JLabel priceL = new JLabel(FormatUtil.formatCurrency(food.getPrice()));
        priceL.setFont(new Font("Segoe UI", Font.BOLD, 18));
        priceL.setForeground(Theme.ORANGE);
        bottomRow.add(priceL, BorderLayout.WEST);

        JButton addBtn = new Theme.ModernButton("+ Add");
        addBtn.addActionListener(e -> {
            int userId = SessionManager.getInstance().getCurrentUserId();
            if (cartDAO.addOrIncrement(userId, food.getFoodId())) {
                addBtn.setText("✓ Added!");
                addBtn.setBackground(Theme.TEAL);
                Timer t = new Timer(1200, ev -> {
                    addBtn.setText("+ Add");
                    addBtn.setBackground(Theme.ORANGE);
                });
                t.setRepeats(false); t.start();
            }
        });
        bottomRow.add(addBtn, BorderLayout.EAST);

        info.add(nameL);
        info.add(Box.createVerticalStrut(2));
        info.add(catL);
        info.add(Box.createVerticalStrut(6));
        info.add(calL);
        info.add(Box.createVerticalStrut(4));
        info.add(bottomRow);

        card.add(imgPanel, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        return card;
    }
}
