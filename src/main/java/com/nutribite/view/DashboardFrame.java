package com.nutribite.view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Main Dashboard / Home frame displayed after user login.
 * Shows health summary, quick-action cards, and navigation sidebar.
 */
public class DashboardFrame extends JFrame {

    private static final Color BG          = Theme.BG;
    private static final Color SIDEBAR_BG  = Theme.SIDEBAR_BG;
    private static final Color PRIMARY     = Theme.ORANGE;
    private static final Color TEXT        = Theme.TEXT;
    private static final Color TEXT_MUTED  = Theme.MUTED;
    private static final Color ACCENT      = Theme.TEAL;

    private AlphaPanel contentArea;
    private JButton activeNavBtn;

    public DashboardFrame() {
        super("NutriBite – Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setMinimumSize(new Dimension(950, 650));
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
        showHome();
        root.add(contentArea, BorderLayout.CENTER);

        setContentPane(root);
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SIDEBAR_BG);
        header.setBorder(new CompoundBorder(
            new javax.swing.border.MatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));
        header.setPreferredSize(new Dimension(0, 60));

        JLabel logo = new JLabel(" NutriBite");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Theme.TEXT);
        FlatSVGIcon logoIcon = Theme.getIcon("home.svg", 24, 24);
        if (logoIcon != null) {
            logoIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            logo.setIcon(logoIcon);
        }

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightPanel.setOpaque(false);

        String userName = SessionManager.getInstance().getDisplayName();
        JLabel userLbl = new JLabel("Hello, " + userName + "! 👋");
        userLbl.setFont(Theme.FONT_BODY);
        userLbl.setForeground(TEXT);

        JButton cartBtn = headerBtn("Cart", "cart.svg");
        cartBtn.addActionListener(e -> showCart());

        JButton logoutBtn = headerBtn("Logout", "logout.svg");
        logoutBtn.setForeground(Theme.DANGER);
        logoutBtn.addActionListener(e -> performLogout());

        rightPanel.add(userLbl);
        rightPanel.add(cartBtn);
        rightPanel.add(logoutBtn);

        header.add(logo, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new CompoundBorder(
            new javax.swing.border.MatteBorder(0, 0, 0, 1, Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        ));

        String[][] navItems = {
            {"home.svg", "Home"},
            {"menu.svg", "Food Menu"},
            {"bmi.svg", "BMI Calculator"},
            {"star.svg", "Recommended"},
            {"cart.svg", "My Cart"},
            {"orders.svg", "My Orders"},
            {"feedback.svg", "Feedback"},
            {"profile.svg", "Profile"}
        };

        for (String[] item : navItems) {
            JButton btn = navButton(item[1], item[0]);
            btn.addActionListener(e -> handleNav(item[1], btn));
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(4));
            if (item[1].equals("Home")) {
                activeNavBtn = btn;
                btn.setBackground(new Color(255, 107, 53, 30));
                btn.setForeground(Theme.ORANGE);
            }
        }
        return sidebar;
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    private void handleNav(String section, JButton btn) {
        if (activeNavBtn != null) {
            activeNavBtn.setBackground(SIDEBAR_BG);
            activeNavBtn.setForeground(TEXT_MUTED);
        }
        btn.setBackground(new Color(255, 107, 53, 30));
        btn.setForeground(Theme.ORANGE);
        activeNavBtn = btn;

        contentArea.removeAll();
        switch (section) {
            case "Home"          -> showHome();
            case "Food Menu"     -> showFoodMenu();
            case "BMI Calculator"-> showBMI();
            case "Recommended"   -> showRecommended();
            case "My Cart"       -> showCart();
            case "My Orders"     -> showOrders();
            case "Feedback"      -> showFeedback();
            case "Profile"       -> showProfile();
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

    // ── Section Loaders ───────────────────────────────────────────────────────

    private void showHome() {
        contentArea.add(new HomePanel(this), BorderLayout.CENTER);
    }

    private void showFoodMenu() {
        contentArea.add(new FoodCatalogPanel(), BorderLayout.CENTER);
    }

    private void showBMI() {
        contentArea.add(new BMIPanel(this), BorderLayout.CENTER);
    }

    private void showRecommended() {
        contentArea.add(new RecommendedFoodPanel(), BorderLayout.CENTER);
    }

    private void showCart() {
        contentArea.add(new CartPanel(this), BorderLayout.CENTER);
    }

    private void showOrders() {
        contentArea.add(new OrderHistoryPanel(this), BorderLayout.CENTER);
    }

    private void showFeedback() {
        contentArea.add(new FeedbackPanel(), BorderLayout.CENTER);
    }

    private void showProfile() {
        contentArea.add(new ProfilePanel(), BorderLayout.CENTER);
    }

    /** Refreshes the content area (called by sub-panels that need to reload). */
    public void refresh(String section) {
        // Update active button in sidebar
        Component[] comps = activeNavBtn.getParent().getComponents();
        for (Component c : comps) {
            if (c instanceof JButton b && b.getText().trim().equalsIgnoreCase(section.replace("My ", ""))) {
                if (activeNavBtn != null) {
                    activeNavBtn.setBackground(SIDEBAR_BG);
                    activeNavBtn.setForeground(TEXT_MUTED);
                }
                b.setBackground(new Color(255, 107, 53, 30));
                b.setForeground(Theme.ORANGE);
                activeNavBtn = b;
                break;
            }
        }

        contentArea.removeAll();
        switch (section) {
            case "Cart", "My Cart"     -> showCart();
            case "Orders", "My Orders" -> showOrders();
            case "BMI Calculator"      -> showBMI();
            case "Recommended"         -> showRecommended();
            case "Food Menu"           -> showFoodMenu();
            default                    -> showHome();
        }
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    private void performLogout() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().clearSession();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    // ── UI Helpers ────────────────────────────────────────────────────────────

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
        btn.setForeground(TEXT_MUTED);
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

    private JButton headerBtn(String text, String iconName) {
        JButton btn = new JButton("  " + text);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(TEXT);
        btn.setBackground(null);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        FlatSVGIcon icon = Theme.getIcon(iconName, 16, 16);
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
