package com.nutribite.view.admin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.dao.UserDAO;
import com.nutribite.model.User;
import com.nutribite.service.BMIService;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Admin panel for viewing all registered customers with health stats.
 */
public class AdminCustomersPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public AdminCustomersPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
        loadUsers();
    }

    private void initUI() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));
        
        JLabel title = new JLabel(" Registered Customers");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        FlatSVGIcon userIcon = Theme.getIcon("profile.svg", 22, 22);
        if (userIcon != null) {
            userIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(userIcon);
        }

        JButton refreshBtn = new JButton("↻ Refresh");
        refreshBtn.setFont(Theme.FONT_SMALL_BOLD);
        refreshBtn.setBackground(Theme.CARD_BG);
        refreshBtn.setForeground(Theme.MUTED);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> loadUsers());
        topBar.add(title, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        String[] cols = {"ID", "Name", "Email", "Phone", "Age", "Gender", "BMI", "Category", "Joined"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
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

        // BMI category colour renderer
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            private final BMIService bmi = new BMIService();
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, focus, r, c);
                String cat = String.valueOf(v);
                if (!cat.equals("–")) setForeground(bmi.getCategoryColor(cat));
                setBackground(Theme.CARD_BG);
                setFont(Theme.FONT_BODY_BOLD);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.CARD_BG);

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void loadUsers() {
        SwingWorker<List<User>, Void> worker = new SwingWorker<>() {
            @Override protected List<User> doInBackground() { return userDAO.findAll(); }
            @Override protected void done() {
                try {
                    List<User> users = get();
                    tableModel.setRowCount(0);
                    for (User u : users) {
                        tableModel.addRow(new Object[]{
                            u.getUserId(), u.getName(), u.getEmail(), u.getPhone(),
                            u.getAge(), u.getGender(),
                            u.getBmiValue() > 0 ? String.format("%.1f", u.getBmiValue()) : "–",
                            u.getBmiCategory() != null ? u.getBmiCategory() : "–",
                            FormatUtil.formatDate(u.getCreatedAt())
                        });
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(AdminCustomersPanel.this,
                        "Error loading customers: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
