package com.nutribite.view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.dao.AdminDAO;
import com.nutribite.model.User;
import com.nutribite.service.BMIService;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Home panel shown in the dashboard.
 * Displays user health summary, BMI status, and quick-action cards.
 */
public class HomePanel extends JPanel {

    private final DashboardFrame parent;
    private final BMIService bmiService = new BMIService();

    public HomePanel(DashboardFrame parent) {
        this.parent = parent;
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        JScrollPane scroll = new JScrollPane(buildContent());
        scroll.setBorder(null);
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.BG);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        User user = SessionManager.getInstance().getCurrentUser();

        // ── 1. Hero Banner ──────────────────────────────────────────────────
        JPanel hero = buildHeroBanner();
        content.add(hero);
        content.add(Box.createVerticalStrut(24));

        // ── 2. Greeting & Subtitle ─────────────────────────────────────────────
        JPanel greetRow = new JPanel(new BorderLayout());
        greetRow.setOpaque(false);
        JLabel greet = new JLabel("Good day, " + (user != null ? user.getName() : "User") + "! 👋");
        greet.setFont(Theme.FONT_TITLE);
        greet.setForeground(Theme.TEXT);
        JLabel sub = new JLabel("Here's your health overview and quick actions.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.MUTED);
        greetRow.add(greet, BorderLayout.NORTH);
        greetRow.add(sub, BorderLayout.CENTER);
        content.add(greetRow);
        content.add(Box.createVerticalStrut(16));

        // ── 3. BMI Summary Card ──────────────────────────────────────────────────
        JPanel bmiCard = buildBmiCard(user);
        bmiCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        content.add(bmiCard);
        content.add(Box.createVerticalStrut(24));

        // ── 4. Quick Action Cards ─────────────────────────────────────────────────
        JLabel qlbl = new JLabel("Quick Actions");
        qlbl.setFont(Theme.FONT_SUBTITLE);
        qlbl.setForeground(Theme.TEXT);
        content.add(qlbl);
        content.add(Box.createVerticalStrut(12));

        JPanel cardRow = new JPanel(new GridLayout(1, 3, 16, 0));
        cardRow.setOpaque(false);
        cardRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        cardRow.add(quickCard("bmi.svg", "BMI Calculator",
            "Check your health status\nand get meal suggestions",
            Theme.TEAL, "BMI Calculator"));
        cardRow.add(quickCard("menu.svg", "Today's Menu",
            "Browse our fresh healthy\nfood selection",
            Theme.ORANGE, "Food Menu"));
        cardRow.add(quickCard("orders.svg", "My Orders",
            "Track your current and\npast orders",
            new Color(255, 152, 0), "My Orders"));

        content.add(cardRow);
        content.add(Box.createVerticalStrut(24));

        // ── 5. Health Tip ────────────────────────────────────────────────────────
        JPanel tipCard = buildTipCard(user);
        tipCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        content.add(tipCard);

        return content;
    }

    private JPanel buildHeroBanner() {
        // Create a panel that paints the hero_banner.png as background with a dark gradient overlay
        JPanel banner = new JPanel() {
            private Image bgImg = null;
            {
                ImageIcon icon = Theme.loadImage("food/hero_banner.png", 1100, 240);
                if (icon != null) bgImg = icon.getImage();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                // Draw background image clipped
                g2.setClip(new java.awt.geom.RoundRectangle2D.Double(0, 0, w, h, 16, 16));
                if (bgImg != null) {
                    // Draw centered cover
                    int iw = bgImg.getWidth(null);
                    int ih = bgImg.getHeight(null);
                    double ratio = Math.max((double) w / iw, (double) h / ih);
                    int nw = (int) (iw * ratio);
                    int nh = (int) (ih * ratio);
                    int nx = (w - nw) / 2;
                    int ny = (h - nh) / 2;
                    g2.drawImage(bgImg, nx, ny, nw, nh, null);
                } else {
                    // Gradient fallback
                    g2.setPaint(new GradientPaint(0, 0, new Color(45, 45, 45), w, h, new Color(20, 20, 20)));
                    g2.fillRoundRect(0, 0, w, h, 16, 16);
                }

                // Dark gradient overlay (heavy on the left, fade to right)
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(10, 10, 10, 230),
                    w * 0.7f, 0, new Color(10, 10, 10, 80)
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 16, 16);

                // Subtle orange accent line on left
                g2.setColor(Theme.ORANGE);
                g2.fillRoundRect(0, 0, 4, h, 4, 4);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        banner.setLayout(new BorderLayout());
        banner.setPreferredSize(new Dimension(0, 200));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        banner.setOpaque(false);

        // Content over banner
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));

        JLabel heroTitle = new JLabel("Fuel Your Body, Nourish Your Soul");
        heroTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heroTitle.setForeground(Color.WHITE);

        JLabel heroSub = new JLabel("Discover delicious, dietitian-approved healthy meals tailored to your BMI.");
        heroSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        heroSub.setForeground(Theme.MUTED);

        JButton ctaBtn = new Theme.ModernButton("Order Healthy Food →");
        ctaBtn.addActionListener(e -> parent.refresh("Food Menu"));

        textPanel.add(heroTitle);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(heroSub);
        textPanel.add(Box.createVerticalStrut(18));
        
        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnWrapper.setOpaque(false);
        btnWrapper.add(ctaBtn);
        textPanel.add(btnWrapper);

        banner.add(textPanel, BorderLayout.WEST);
        return banner;
    }

    private JPanel buildBmiCard(User user) {
        Theme.CardPanel card = new Theme.CardPanel(16, false);
        card.setLayout(new BorderLayout(20, 0));
        card.setBackground(Theme.GLASS_BG);
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel left = new JPanel(new GridLayout(1, 3, 20, 0));
        left.setOpaque(false);

        if (user != null && user.getBmiValue() > 0) {
            String cat   = user.getBmiCategory();
            Color  color = bmiService.getCategoryColor(cat);
            int[]  range = bmiService.getCalorieRange(cat);

            left.add(stat("BMI Score", String.format("%.1f", user.getBmiValue()), color));
            left.add(stat("Category", cat, color));
            left.add(stat("Calorie Goal", range[0] + " – " + range[1] + " kcal/day", Theme.TEXT));
        } else {
            JLabel noData = new JLabel(" Calculate your BMI to get personalised meal recommendations →");
            noData.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noData.setForeground(Theme.MUTED);
            FlatSVGIcon infoIcon = Theme.getIcon("info.svg", 18, 18);
            if (infoIcon != null) {
                infoIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
                noData.setIcon(infoIcon);
            }
            left.add(noData);
        }

        JButton bmiBtn = new Theme.ModernButton("Calculate BMI →", Theme.TEAL, Theme.TEAL_HOVER);
        bmiBtn.setFont(Theme.FONT_BODY_BOLD);
        bmiBtn.addActionListener(e -> parent.refresh("BMI Calculator"));

        card.add(left, BorderLayout.CENTER);
        
        JPanel btnWrapper = new JPanel(new GridBagLayout());
        btnWrapper.setOpaque(false);
        btnWrapper.add(bmiBtn);
        card.add(btnWrapper, BorderLayout.EAST);
        return card;
    }

    private JPanel stat(String label, String value, Color valColor) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.MUTED);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 18));
        val.setForeground(valColor);
        p.add(lbl);
        p.add(val);
        return p;
    }

    private JPanel quickCard(String iconName, String title, String desc, Color accent, String navSection) {
        Theme.CardPanel card = new Theme.CardPanel(16, true);
        card.setLayout(new BorderLayout(0, 8));
        card.setBackground(Theme.GLASS_BG);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLbl = new JLabel("  " + title);
        titleLbl.setFont(Theme.FONT_BODY_BOLD);
        titleLbl.setForeground(Theme.TEXT);
        FlatSVGIcon icon = Theme.getIcon(iconName, 20, 20);
        if (icon != null) {
            icon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> accent));
            titleLbl.setIcon(icon);
        }

        JLabel descLbl = new JLabel("<html>" + desc.replace("\n", "<br>") + "</html>");
        descLbl.setFont(Theme.FONT_SMALL);
        descLbl.setForeground(Theme.MUTED);

        JButton btn = new Theme.ModernButton("Open →", accent, accent.brighter());
        btn.setFont(Theme.FONT_SMALL_BOLD);
        btn.addActionListener(e -> parent.refresh(navSection));

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(descLbl, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildTipCard(User user) {
        Theme.CardPanel card = new Theme.CardPanel(12, false);
        card.setBackground(new Color(76, 175, 80, 15)); // Soft green background
        card.setCustomBorderColor(new Color(76, 175, 80, 50));
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        String tip = "";
        if (user != null && user.getBmiCategory() != null) {
            tip += bmiService.getHealthAdvice(user.getBmiCategory());
        } else {
            tip += "Stay hydrated! Drink at least 8 glasses of water daily for optimal health and metabolism.";
        }

        JLabel tipLbl = new JLabel("<html>" + tip + "</html>");
        tipLbl.setFont(Theme.FONT_BODY);
        tipLbl.setForeground(new Color(200, 230, 201));
        
        FlatSVGIcon infoIcon = Theme.getIcon("info.svg", 18, 18);
        if (infoIcon != null) {
            infoIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> new Color(76, 175, 80)));
            tipLbl.setIcon(infoIcon);
        }
        
        card.add(tipLbl, BorderLayout.CENTER);
        return card;
    }
}
