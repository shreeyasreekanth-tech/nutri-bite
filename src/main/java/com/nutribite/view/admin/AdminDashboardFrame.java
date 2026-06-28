package com.nutribite.view.admin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.dao.AdminDAO;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Main admin dashboard with sidebar navigation to all admin panels.
 * Shows key stats at the top.
 */
public class AdminDashboardFrame extends JFrame {

    private static final Color BG          = Theme.BG;
    private static final Color SIDEBAR_BG  = Theme.SIDEBAR_BG;
    private static final Color PRIMARY     = Theme.ORANGE;
    private static final Color TEXT        = Theme.TEXT;
    private static final Color MUTED       = Theme.MUTED;

    private AlphaPanel contentArea;
    private JButton activeNavBtn;
    private final AdminDAO adminDAO = new AdminDAO();

    public AdminDashboardFrame() {
        super("NutriBite – Admin Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.WEST);

        contentArea = new AlphaPanel(new BorderLayout());
        contentArea.setBackground(BG);
        showSummary();
        root.add(contentArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SIDEBAR_BG);
        header.setBorder(new CompoundBorder(
            new javax.swing.border.MatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));
        header.setPreferredSize(new Dimension(0, 60));

        JLabel logo = new JLabel(" NutriBite Admin Portal");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Theme.TEXT);
        FlatSVGIcon logoIcon = Theme.getIcon("home.svg", 24, 24);
        if (logoIcon != null) {
            logoIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            logo.setIcon(logoIcon);
        }

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);

        String adminName = SessionManager.getInstance().getDisplayName();
        JLabel nameLbl = new JLabel("Logged in: " + adminName);
        nameLbl.setFont(Theme.FONT_BODY);
        nameLbl.setForeground(Theme.MUTED);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(Theme.FONT_BODY_BOLD);
        logoutBtn.setForeground(Theme.DANGER);
        logoutBtn.setBackground(null);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            SessionManager.getInstance().clearSession();
            dispose();
            new AdminLoginFrame().setVisible(true);
        });

        right.add(nameLbl);
        right.add(logoutBtn);
        header.add(logo, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new CompoundBorder(
            new javax.swing.border.MatteBorder(0, 0, 0, 1, Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        ));

        String[][] nav = {
            {"home.svg", "Dashboard"},
            {"menu.svg", "Manage Foods"},
            {"orders.svg", "All Orders"},
            {"profile.svg", "Customers"},
            {"star.svg", "Sales Report"},
        };

        for (int i = 0; i < nav.length; i++) {
            final int idx = i;
            JButton btn = navButton(nav[i][1], nav[i][0]);
            btn.addActionListener(e -> {
                if (activeNavBtn != null) {
                    activeNavBtn.setBackground(SIDEBAR_BG);
                    activeNavBtn.setForeground(MUTED);
                }
                btn.setBackground(new Color(255, 107, 53, 30));
                btn.setForeground(Theme.ORANGE);
                activeNavBtn = btn;
                handleNav(nav[idx][1]);
            });
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(4));
            if (i == 0) {
                activeNavBtn = btn;
                btn.setBackground(new Color(255, 107, 53, 30));
                btn.setForeground(Theme.ORANGE);
            }
        }
        return sidebar;
    }

    private void handleNav(String section) {
        contentArea.removeAll();
        switch (section) {
            case "Dashboard"     -> showSummary();
            case "Manage Foods"  -> contentArea.add(new AdminFoodPanel(), BorderLayout.CENTER);
            case "All Orders"    -> contentArea.add(new AdminOrdersPanel(), BorderLayout.CENTER);
            case "Customers"     -> contentArea.add(new AdminCustomersPanel(), BorderLayout.CENTER);
            case "Sales Report"  -> contentArea.add(new AdminReportPanel(), BorderLayout.CENTER);
        }
        
        // Soft fade-in transition
        contentArea.setAlpha(0f);
        contentArea.revalidate();
        contentArea.repaint();
        
        Timer timer = new Timer(15, null);
        final float[] alpha = {0f};
        timer.addActionListener(e -> {
            alpha[0] += 0.1f;
            if (alpha[0] >= 1.0f) {
                alpha[0] = 1.0f;
                timer.stop();
            }
            contentArea.setAlpha(alpha[0]);
        });
        timer.start();
    }

    private void showSummary() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel(" Admin Dashboard");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(TEXT);
        FlatSVGIcon dIcon = Theme.getIcon("home.svg", 22, 22);
        if (dIcon != null) {
            dIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(dIcon);
        }

        JLabel sub = new JLabel("Overview of NutriBite system metrics today");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(MUTED);

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(24));

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        int users    = adminDAO.getTotalUserCount();
        int foods    = adminDAO.getTotalFoodCount();
        int orders   = adminDAO.getTodayOrderCount();
        double rev   = adminDAO.getTodayRevenue();

        statsRow.add(statCard("Total Users",   String.valueOf(users),   new Color(33, 150, 243)));
        statsRow.add(statCard("Food Items",   String.valueOf(foods),   new Color(76, 175, 80)));
        statsRow.add(statCard("Today's Orders", String.valueOf(orders),  Theme.ORANGE));
        statsRow.add(statCard("Today's Revenue", FormatUtil.formatCurrency(rev), Theme.TEAL));

        panel.add(statsRow);
        panel.add(Box.createVerticalStrut(24));

        // Quick action cards
        JLabel qlbl = new JLabel("Quick Actions");
        qlbl.setFont(Theme.FONT_SUBTITLE);
        qlbl.setForeground(TEXT);
        panel.add(qlbl);
        panel.add(Box.createVerticalStrut(12));

        JPanel qRow = new JPanel(new GridLayout(1, 3, 16, 0));
        qRow.setOpaque(false);
        qRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        qRow.add(qaCard("➕ Add New Food", "Add a new food item\nto the catalog", Theme.TEAL,
            e -> handleNav("Manage Foods")));
        qRow.add(qaCard("📋 View Orders", "Monitor and update\norder statuses", Theme.ORANGE,
            e -> handleNav("All Orders")));
        qRow.add(qaCard("📈 Sales Report", "View daily sales\nand analytics", new Color(156, 39, 176),
            e -> handleNav("Sales Report")));

        panel.add(qRow);
        
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        contentArea.add(scroll, BorderLayout.CENTER);
    }

    private JPanel statCard(String label, String value, Color color) {
        Theme.CardPanel card = new Theme.CardPanel(16, false);
        card.setLayout(new GridLayout(2, 1, 0, 4));
        card.setBackground(Theme.GLASS_BG);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setCustomBorderColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));

        JLabel valLbl = new JLabel(value, SwingConstants.CENTER);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valLbl.setForeground(color);
        JLabel lblLbl = new JLabel(label, SwingConstants.CENTER);
        lblLbl.setFont(Theme.FONT_SMALL_BOLD);
        lblLbl.setForeground(MUTED);
        card.add(valLbl);
        card.add(lblLbl);
        return card;
    }

    private JPanel qaCard(String title, String desc, Color color, java.awt.event.ActionListener action) {
        Theme.CardPanel card = new Theme.CardPanel(16, true);
        card.setLayout(new BorderLayout(0, 8));
        card.setBackground(Theme.GLASS_BG);
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        card.setCustomBorderColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));

        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_BODY_BOLD);
        t.setForeground(color);
        JLabel d = new JLabel("<html>" + desc.replace("\n", "<br>") + "</html>");
        d.setFont(Theme.FONT_SMALL);
        d.setForeground(MUTED);

        JButton btn = new Theme.ModernButton("Open →", color, color.brighter());
        btn.setFont(Theme.FONT_SMALL_BOLD);
        btn.addActionListener(action);

        card.add(t, BorderLayout.NORTH);
        card.add(d, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    private JButton navButton(String text, String iconName) {
        JButton btn = new JButton("  " + text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover() && activeNavBtn != this) {
                    g2.setColor(new Color(255, 255, 255, 8));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                } else if (activeNavBtn == this) {
                    g2.setColor(new Color(255, 107, 53, 20));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(MUTED);
        btn.setBackground(SIDEBAR_BG);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        FlatSVGIcon icon = Theme.getIcon(iconName, 18, 18);
        if (icon != null) {
            btn.setIcon(icon);
        }
        return btn;
    }

    private static class AlphaPanel extends JPanel {
        private float alpha = 1.0f;

        public AlphaPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        public void setAlpha(float alpha) {
            this.alpha = alpha;
            repaint();
        }

        @Override
        public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            super.paint(g2);
            g2.dispose();
        }
    }
}
