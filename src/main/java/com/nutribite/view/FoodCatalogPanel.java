package com.nutribite.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.dao.FoodDAO;
import com.nutribite.dao.CartDAO;
import com.nutribite.model.Food;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 * Food catalog panel showing all available food items with search and filter.
 */
public class FoodCatalogPanel extends JPanel {

    private final FoodDAO foodDAO = new FoodDAO();
    private final CartDAO cartDAO = new CartDAO();

    private JPanel gridPanel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private List<Food> allFoods;

    public FoodCatalogPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
        loadFoods();
    }

    private void initUI() {
        // ── Top bar ───────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));

        JLabel title = new JLabel(" Healthy Food Menu");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        FlatSVGIcon menuIcon = Theme.getIcon("menu.svg", 22, 22);
        if (menuIcon != null) {
            menuIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(menuIcon);
        }

        searchField = new JTextField(18);
        styleInput(searchField, "Search food...");
        FlatSVGIcon searchIcon = Theme.getIcon("search.svg", 16, 16);
        if (searchIcon != null) {
            searchIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.MUTED));
            searchField.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, searchIcon);
        }

        JButton searchBtn = new Theme.ModernButton("Search");
        searchBtn.addActionListener(e -> filterFoods());

        // Category filter
        List<String> categories = foodDAO.findAllCategories();
        String[] cats = new String[categories.size() + 1];
        cats[0] = "All Categories";
        for (int i = 0; i < categories.size(); i++) cats[i + 1] = categories.get(i);
        categoryFilter = new JComboBox<>(cats);
        styleCombo(categoryFilter);
        categoryFilter.addActionListener(e -> filterFoods());

        topBar.add(title);
        topBar.add(Box.createHorizontalStrut(20));
        topBar.add(searchField);
        topBar.add(searchBtn);
        topBar.add(categoryFilter);

        // ── Food grid ─────────────────────────────────────────────────────────
        gridPanel = new JPanel(new GridLayout(0, 3, 20, 20));
        gridPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(null);
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void loadFoods() {
        SwingWorker<List<Food>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Food> doInBackground() {
                return foodDAO.findAvailable();
            }
            @Override
            protected void done() {
                try {
                    allFoods = get();
                    renderFoods(allFoods);
                } catch (Exception e) {
                    showError("Could not load food items: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void filterFoods() {
        if (allFoods == null) return;
        String keyword  = searchField.getText().trim().toLowerCase();
        String category = (String) categoryFilter.getSelectedItem();
        List<Food> filtered = allFoods.stream()
            .filter(f -> keyword.isEmpty() || f.getName().toLowerCase().contains(keyword))
            .filter(f -> "All Categories".equals(category) || f.getCategory().equals(category))
            .toList();
        renderFoods(filtered);
    }

    private void renderFoods(List<Food> foods) {
        gridPanel.removeAll();
        if (foods.isEmpty()) {
            JLabel empty = new JLabel("No food items found.", SwingConstants.CENTER);
            empty.setForeground(Theme.MUTED);
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            gridPanel.setLayout(new BorderLayout());
            gridPanel.add(empty, BorderLayout.CENTER);
        } else {
            gridPanel.setLayout(new GridLayout(0, 3, 20, 20));
            for (Food food : foods) {
                gridPanel.add(buildFoodCard(food));
            }
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel buildFoodCard(Food food) {
        Theme.CardPanel card = new Theme.CardPanel(16, true);
        card.setLayout(new BorderLayout(0, 0));
        card.setBackground(Theme.GLASS_BG);

        // Real Food Image
        ImageIcon icon = Theme.loadImage(food.getImagePath(), 280, 140);
        Image image = icon != null ? icon.getImage() : null;
        Theme.ImagePanel imgPanel = new Theme.ImagePanel(image, 16);
        imgPanel.setPreferredSize(new Dimension(0, 140));
        imgPanel.setLayout(new BorderLayout());

        // Overlay category badge and rating
        JPanel overlayTop = new JPanel(new BorderLayout());
        overlayTop.setOpaque(false);
        overlayTop.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));

        JLabel ratingLbl = new JLabel("★ 4.5"); // default rating or dynamic
        ratingLbl.setFont(Theme.FONT_SMALL_BOLD);
        ratingLbl.setForeground(Color.WHITE);
        ratingLbl.setBackground(Theme.TEAL);
        ratingLbl.setOpaque(true);
        ratingLbl.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        overlayTop.add(ratingLbl, BorderLayout.EAST);
        imgPanel.add(overlayTop, BorderLayout.NORTH);

        // Info panel
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel nameLbl = new JLabel(FormatUtil.truncate(food.getName(), 24));
        nameLbl.setFont(Theme.FONT_SUBTITLE);
        nameLbl.setForeground(Theme.TEXT);

        JLabel catLbl = new JLabel(food.getCategory());
        catLbl.setFont(Theme.FONT_SMALL_BOLD);
        catLbl.setForeground(Theme.TEAL);

        JLabel calLbl = new JLabel("🔥 " + food.getCalories() + " kcal");
        calLbl.setFont(Theme.FONT_SMALL);
        calLbl.setForeground(Theme.MUTED);

        // Macros Row
        JPanel macroRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        macroRow.setOpaque(false);
        macroRow.add(macroChip("P: " + food.getProteinG() + "g", new Color(33, 150, 243)));
        macroRow.add(macroChip("C: " + food.getCarbsG() + "g", new Color(76, 175, 80)));
        macroRow.add(macroChip("F: " + food.getFatG() + "g", new Color(255, 152, 0)));

        // Price & Buttons Row
        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setOpaque(false);
        bottomRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JLabel priceLbl = new JLabel(FormatUtil.formatCurrency(food.getPrice()));
        priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        priceLbl.setForeground(Theme.ORANGE);
        bottomRow.add(priceLbl, BorderLayout.WEST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnRow.setOpaque(false);

        JButton detailBtn = new JButton("Details");
        detailBtn.setFont(Theme.FONT_SMALL_BOLD);
        detailBtn.setForeground(Theme.TEXT);
        detailBtn.setBackground(null);
        detailBtn.setContentAreaFilled(false);
        detailBtn.setBorderPainted(false);
        detailBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        detailBtn.addActionListener(e -> showDetails(food));

        JButton addBtn = new Theme.ModernButton("+ Add");
        addBtn.addActionListener(e -> addToCart(food, addBtn));

        if (!food.isAvailable()) {
            addBtn.setText("Out of Stock");
            addBtn.setEnabled(false);
        }

        btnRow.add(detailBtn);
        btnRow.add(addBtn);
        bottomRow.add(btnRow, BorderLayout.EAST);

        info.add(nameLbl);
        info.add(Box.createVerticalStrut(2));
        info.add(catLbl);
        info.add(Box.createVerticalStrut(6));
        info.add(calLbl);
        info.add(Box.createVerticalStrut(6));
        info.add(macroRow);
        info.add(Box.createVerticalStrut(4));
        info.add(bottomRow);

        card.add(imgPanel, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private void addToCart(Food food, JButton btn) {
        int userId = SessionManager.getInstance().getCurrentUserId();
        if (userId == 0) { showError("Please log in to add items."); return; }
        boolean ok = cartDAO.addOrIncrement(userId, food.getFoodId());
        if (ok) {
            btn.setText("✓ Added!");
            btn.setBackground(Theme.TEAL);
            Timer t = new Timer(1200, e2 -> {
                btn.setText("+ Add");
                btn.setBackground(Theme.ORANGE);
            });
            t.setRepeats(false);
            t.start();
        } else {
            showError("Could not add item to cart.");
        }
    }

    private void showDetails(Food food) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            food.getName(), true);
        dlg.setSize(440, 480);
        dlg.setLocationRelativeTo(this);
        dlg.setBackground(Theme.BG);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.CARD_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Image
        ImageIcon icon = Theme.loadImage(food.getImagePath(), 400, 180);
        Theme.ImagePanel imgPanel = new Theme.ImagePanel(icon != null ? icon.getImage() : null, 16);
        imgPanel.setPreferredSize(new Dimension(0, 180));
        imgPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        JLabel nameLbl = new JLabel(food.getName());
        nameLbl.setFont(Theme.FONT_TITLE);
        nameLbl.setForeground(Theme.TEXT);
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel catLbl = new JLabel(food.getCategory());
        catLbl.setFont(Theme.FONT_BODY_BOLD);
        catLbl.setForeground(Theme.TEAL);
        catLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea desc = new JTextArea(food.getDescription());
        desc.setFont(Theme.FONT_BODY);
        desc.setForeground(Theme.MUTED);
        desc.setBackground(Theme.CARD_BG);
        desc.setWrapStyleWord(true);
        desc.setLineWrap(true);
        desc.setEditable(false);
        desc.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel macros = new JPanel(new GridLayout(2, 2, 12, 8));
        macros.setOpaque(false);
        macros.add(statBox("Calories", food.getCalories() + " kcal", Theme.ORANGE));
        macros.add(statBox("Protein", food.getProteinG() + " g", new Color(33, 150, 243)));
        macros.add(statBox("Carbs", food.getCarbsG() + " g", new Color(76, 175, 80)));
        macros.add(statBox("Fat", food.getFatG() + " g", Theme.DANGER));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        
        JLabel priceLbl = new JLabel(FormatUtil.formatCurrency(food.getPrice()));
        priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        priceLbl.setForeground(Theme.ORANGE);
        footer.add(priceLbl, BorderLayout.WEST);

        JButton closeBtn = new Theme.ModernButton("Close", Theme.CARD_BG, Theme.BG);
        closeBtn.addActionListener(e -> dlg.dispose());
        footer.add(closeBtn, BorderLayout.EAST);

        p.add(imgPanel);
        p.add(Box.createVerticalStrut(12));
        p.add(nameLbl);
        p.add(catLbl);
        p.add(desc);
        p.add(macros);
        p.add(Box.createVerticalStrut(12));
        p.add(footer);

        dlg.setContentPane(p);
        dlg.setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JLabel macroChip(String text, Color color) {
        JLabel chip = new JLabel("  " + text + "  ");
        chip.setFont(Theme.FONT_SMALL_BOLD);
        chip.setForeground(color);
        chip.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
        chip.setOpaque(true);
        chip.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        return chip;
    }

    private JPanel statBox(String label, String value, Color color) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setBackground(Theme.BG);
        p.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SMALL);
        l.setForeground(Theme.MUTED);
        JLabel v = new JLabel(value);
        v.setFont(Theme.FONT_BODY_BOLD);
        v.setForeground(color);
        p.add(l); p.add(v);
        return p;
    }

    private void styleInput(JTextField tf, String placeholder) {
        tf.setBackground(Theme.CARD_BG);
        tf.setForeground(Theme.TEXT);
        tf.setCaretColor(Theme.TEXT);
        tf.setFont(Theme.FONT_BODY);
        tf.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(Theme.CARD_BG);
        cb.setForeground(Theme.TEXT);
        cb.setFont(Theme.FONT_BODY);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
