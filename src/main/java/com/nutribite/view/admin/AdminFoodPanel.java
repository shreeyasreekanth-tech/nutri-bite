package com.nutribite.view.admin;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.dao.FoodDAO;
import com.nutribite.model.Food;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.Theme;
import com.nutribite.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Admin panel for managing food items: add, edit, delete, toggle availability.
 */
public class AdminFoodPanel extends JPanel {

    private final FoodDAO foodDAO = new FoodDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Food> foods;

    public AdminFoodPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
        loadFoods();
    }

    private void initUI() {
        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        JLabel title = new JLabel(" Manage Food Items");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        FlatSVGIcon foodIcon = Theme.getIcon("menu.svg", 22, 22);
        if (foodIcon != null) {
            foodIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(foodIcon);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);

        JButton addBtn = new Theme.ModernButton("Add Food");
        addBtn.addActionListener(e -> openFoodDialog(null));

        JButton refreshBtn = new JButton("↻ Refresh");
        refreshBtn.setFont(Theme.FONT_SMALL_BOLD);
        refreshBtn.setBackground(Theme.CARD_BG);
        refreshBtn.setForeground(Theme.MUTED);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> loadFoods());

        btnRow.add(refreshBtn);
        btnRow.add(addBtn);
        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(btnRow, BorderLayout.EAST);

        // Table
        String[] cols = {"ID", "Name", "Category", "Price", "Calories", "Stock", "Available", "Edit", "Delete"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 7 || c == 8; }
        };
        table = new JTable(tableModel);
        styleTable();

        // Button columns
        table.getColumnModel().getColumn(7).setCellRenderer(new BtnRenderer("Edit", Theme.TEAL));
        table.getColumnModel().getColumn(7).setCellEditor(new BtnEditor(new JCheckBox(), "Edit",
            Theme.TEAL, r -> openFoodDialog(foods.get(r))));
        table.getColumnModel().getColumn(8).setCellRenderer(new BtnRenderer("Delete", Theme.DANGER));
        table.getColumnModel().getColumn(8).setCellEditor(new BtnEditor(new JCheckBox(), "Delete",
            Theme.DANGER, r -> deleteFood(foods.get(r))));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.CARD_BG);

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void loadFoods() {
        SwingWorker<List<Food>, Void> worker = new SwingWorker<>() {
            @Override protected List<Food> doInBackground() { return foodDAO.findAll(); }
            @Override protected void done() {
                try {
                    foods = get();
                    tableModel.setRowCount(0);
                    for (Food f : foods) {
                        tableModel.addRow(new Object[]{
                            f.getFoodId(),
                            f.getName(),
                            f.getCategory(),
                            FormatUtil.formatCurrency(f.getPrice()),
                            f.getCalories() + " kcal",
                            f.getStockQty(),
                            f.isAvailable() ? "✅ Yes" : "❌ No",
                            "Edit",
                            "Delete"
                        });
                    }
                } catch (Exception e) {
                    showErr("Error loading foods: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void openFoodDialog(Food existing) {
        boolean isEdit = existing != null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            isEdit ? "Edit Food Item" : "Add New Food Item", true);
        dlg.setSize(500, 600);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Fields
        JTextField nameF  = dlgField(isEdit ? existing.getName() : "", "Food name");
        JTextArea  descF  = new JTextArea(isEdit ? existing.getDescription() : "", 3, 20);
        descF.setFont(Theme.FONT_BODY);
        descF.setBackground(Theme.BG);
        descF.setForeground(Theme.TEXT);
        descF.setCaretColor(Theme.TEXT);
        descF.setLineWrap(true);
        descF.setWrapStyleWord(true);
        descF.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JTextField priceF    = dlgField(isEdit ? String.valueOf(existing.getPrice()) : "", "e.g. 150");
        JTextField categoryF = dlgField(isEdit ? existing.getCategory() : "", "e.g. Protein Bowls");
        JTextField caloriesF = dlgField(isEdit ? String.valueOf(existing.getCalories()) : "", "e.g. 350");
        JTextField proteinF  = dlgField(isEdit ? String.valueOf(existing.getProteinG()) : "", "e.g. 25");
        JTextField carbsF    = dlgField(isEdit ? String.valueOf(existing.getCarbsG()) : "", "e.g. 45");
        JTextField fatF      = dlgField(isEdit ? String.valueOf(existing.getFatG()) : "", "e.g. 10");
        JTextField stockF    = dlgField(isEdit ? String.valueOf(existing.getStockQty()) : "100", "e.g. 100");

        // BMI suitable checkboxes
        Set<String> suitable = isEdit ? existing.getBmiSuitable() : new HashSet<>(
            Arrays.asList("Underweight", "Normal", "Overweight", "Obese"));
        JCheckBox underCb = new JCheckBox("Underweight", suitable.contains("Underweight"));
        JCheckBox normCb  = new JCheckBox("Normal",      suitable.contains("Normal"));
        JCheckBox overCb  = new JCheckBox("Overweight",  suitable.contains("Overweight"));
        JCheckBox obsCb   = new JCheckBox("Obese",       suitable.contains("Obese"));
        for (JCheckBox cb : new JCheckBox[]{underCb, normCb, overCb, obsCb}) {
            cb.setBackground(Theme.CARD_BG); cb.setForeground(Theme.MUTED);
            cb.setFont(Theme.FONT_SMALL_BOLD);
        }

        panel.add(dlgRow("Food Name", nameF));
        panel.add(dlgRow("Description", new JScrollPane(descF) {{ setBorder(null); }}));
        JPanel priceRow = new JPanel(new GridLayout(1, 2, 10, 0)); priceRow.setOpaque(false);
        priceRow.add(dlgRow("Price (₹)", priceF));
        priceRow.add(dlgRow("Category", categoryF));
        priceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        panel.add(priceRow);
        JPanel macroRow = new JPanel(new GridLayout(1, 4, 8, 0)); macroRow.setOpaque(false);
        macroRow.add(dlgRow("Calories", caloriesF));
        macroRow.add(dlgRow("Protein(g)", proteinF));
        macroRow.add(dlgRow("Carbs(g)", carbsF));
        macroRow.add(dlgRow("Fat(g)", fatF));
        macroRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        panel.add(macroRow);
        panel.add(dlgRow("Stock Qty", stockF));

        JPanel bmiRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bmiRow.setOpaque(false);
        JLabel suitLbl = new JLabel("Suitable for:");
        suitLbl.setForeground(Theme.MUTED);
        suitLbl.setFont(Theme.FONT_SMALL_BOLD);
        bmiRow.add(suitLbl);
        bmiRow.add(underCb); bmiRow.add(normCb); bmiRow.add(overCb); bmiRow.add(obsCb);
        panel.add(bmiRow);
        panel.add(Box.createVerticalStrut(12));

        JButton saveBtn = new Theme.ModernButton(isEdit ? "Save Changes" : "Add Food");
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        saveBtn.addActionListener(e -> {
            try {
                Food food = isEdit ? existing : new Food();
                food.setName(nameF.getText().trim());
                food.setDescription(descF.getText().trim());
                food.setPrice(Double.parseDouble(priceF.getText().trim()));
                food.setCategory(categoryF.getText().trim());
                food.setCalories(Integer.parseInt(caloriesF.getText().trim()));
                food.setProteinG(Double.parseDouble(proteinF.getText().trim()));
                food.setCarbsG(Double.parseDouble(carbsF.getText().trim()));
                food.setFatG(Double.parseDouble(fatF.getText().trim()));
                food.setStockQty(Integer.parseInt(stockF.getText().trim()));
                food.setAvailable(true);
                Set<String> sel = new HashSet<>();
                if (underCb.isSelected()) sel.add("Underweight");
                if (normCb.isSelected())  sel.add("Normal");
                if (overCb.isSelected())  sel.add("Overweight");
                if (obsCb.isSelected())   sel.add("Obese");
                food.setBmiSuitable(sel);

                boolean ok = isEdit ? foodDAO.update(food) : foodDAO.insert(food);
                if (ok) {
                    dlg.dispose();
                    loadFoods();
                    JOptionPane.showMessageDialog(this,
                        (isEdit ? "Food updated" : "Food added") + " successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } else showErr("Operation failed.");
            } catch (NumberFormatException ex) {
                showErr("Please enter valid numeric values for price, calories, etc.");
            }
        });
        panel.add(saveBtn);
        
        dlg.setContentPane(new JScrollPane(panel) {{ setBorder(null); setBackground(Theme.BG); }});
        dlg.setVisible(true);
    }

    private void deleteFood(Food food) {
        int res = JOptionPane.showConfirmDialog(this,
            "Delete '" + food.getName() + "'? This cannot be undone.",
            "Delete Food", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res == JOptionPane.YES_OPTION) {
            if (foodDAO.delete(food.getFoodId())) {
                loadFoods();
                JOptionPane.showMessageDialog(this, "Food deleted successfully.", "Deleted",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                showErr("Cannot delete food that is part of existing orders.");
            }
        }
    }

    private void styleTable() {
        table.setBackground(Theme.CARD_BG);
        table.setForeground(Theme.TEXT);
        table.setFont(Theme.FONT_BODY);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.BORDER_COLOR);
        table.setSelectionBackground(new Color(255, 107, 53, 30));
        table.setSelectionForeground(Theme.TEXT);
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.SIDEBAR_BG);
        header.setForeground(Theme.TEXT);
        header.setFont(Theme.FONT_BODY_BOLD);
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR));
    }

    private JTextField dlgField(String value, String placeholder) {
        JTextField tf = new JTextField(value);
        tf.setBackground(Theme.BG);
        tf.setForeground(Theme.TEXT);
        tf.setCaretColor(Theme.TEXT);
        tf.setFont(Theme.FONT_BODY);
        tf.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return tf;
    }

    private JPanel dlgRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        return p;
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ── Button Renderer/Editor ─────────────────────────────────────────────────

    static class BtnRenderer extends JButton implements TableCellRenderer {
        public BtnRenderer(String text, Color color) {
            setText(text); setOpaque(true); setBackground(color);
            setForeground(Color.WHITE); setFont(Theme.FONT_SMALL_BOLD);
            setBorderPainted(false);
        }
        @Override public Component getTableCellRendererComponent(
            JTable t, Object v, boolean sel, boolean focus, int r, int c) { return this; }
    }

    static class BtnEditor extends DefaultCellEditor {
        private JButton btn;
        private int currentRow;
        interface RowAction { void act(int row); }
        public BtnEditor(JCheckBox cb, String text, Color color, RowAction action) {
            super(cb);
            btn = new JButton(text);
            btn.setBackground(color); btn.setForeground(Color.WHITE);
            btn.setFont(Theme.FONT_SMALL_BOLD); btn.setBorderPainted(false);
            btn.addActionListener(e -> { fireEditingStopped(); action.act(currentRow); });
        }
        @Override public Component getTableCellEditorComponent(
            JTable t, Object v, boolean sel, int r, int c) { currentRow = r; return btn; }
        @Override public Object getCellEditorValue() { return btn.getText(); }
    }
}
