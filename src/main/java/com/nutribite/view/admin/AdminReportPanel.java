package com.nutribite.view.admin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.config.DatabaseConnection;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

/**
 * Admin sales report panel showing revenue, top foods, and order statistics.
 */
public class AdminReportPanel extends JPanel {

    public AdminReportPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));
        
        JLabel title = new JLabel(" Sales Report");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        FlatSVGIcon reportIcon = Theme.getIcon("star.svg", 22, 22);
        if (reportIcon != null) {
            reportIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(reportIcon);
        }
        topBar.add(title, BorderLayout.WEST);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        // Key metrics
        JPanel metricsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        metricsRow.setOpaque(false);
        metricsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        Map<String, Object> stats = fetchStats();
        metricsRow.add(metricCard("Total Revenue", FormatUtil.formatCurrency((double) stats.get("totalRevenue")), Theme.ORANGE));
        metricsRow.add(metricCard("Total Orders", String.valueOf(stats.get("totalOrders")), new Color(33, 150, 243)));
        metricsRow.add(metricCard("Avg Order Value", FormatUtil.formatCurrency((double) stats.get("avgOrder")), new Color(76, 175, 80)));
        metricsRow.add(metricCard("Delivered Orders", String.valueOf(stats.get("delivered")), Theme.TEAL));

        content.add(metricsRow);
        content.add(Box.createVerticalStrut(24));

        // Top 5 foods by sales
        JLabel topFoodsLbl = new JLabel("🏆 Top 5 Best-Selling Items");
        topFoodsLbl.setFont(Theme.FONT_SUBTITLE);
        topFoodsLbl.setForeground(Theme.TEXT);
        content.add(topFoodsLbl);
        content.add(Box.createVerticalStrut(12));

        @SuppressWarnings("unchecked")
        List<String[]> topFoods = (List<String[]>) stats.get("topFoods");
        Theme.CardPanel foodBars = new Theme.CardPanel(16, false);
        foodBars.setLayout(new BoxLayout(foodBars, BoxLayout.Y_AXIS));
        foodBars.setBackground(Theme.GLASS_BG);
        foodBars.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        int i = 1;
        for (String[] row : topFoods) {
            foodBars.add(topFoodRow(i++ + ". " + row[0], row[1] + " orders", Double.parseDouble(row[2])));
            foodBars.add(Box.createVerticalStrut(10));
        }
        foodBars.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        content.add(foodBars);
        content.add(Box.createVerticalStrut(24));

        // Orders by status
        JLabel statusLbl = new JLabel("📦 Orders by Status");
        statusLbl.setFont(Theme.FONT_SUBTITLE);
        statusLbl.setForeground(Theme.TEXT);
        content.add(statusLbl);
        content.add(Box.createVerticalStrut(12));

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        statusRow.setOpaque(false);
        @SuppressWarnings("unchecked")
        Map<String, Integer> statusMap = (Map<String, Integer>) stats.get("statusBreakdown");
        Map<String, Color> statusColors = Map.of(
            "Placed", Theme.TEAL,
            "Preparing", new Color(255, 152, 0),
            "Ready", new Color(76, 175, 80),
            "Delivered", new Color(76, 175, 80),
            "Cancelled", Theme.DANGER
        );
        statusMap.forEach((status, count) ->
            statusRow.add(statusChip(status + ": " + count,
                statusColors.getOrDefault(status, Theme.MUTED)))
        );
        statusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        content.add(statusRow);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private Map<String, Object> fetchStats() {
        Map<String, Object> map = new HashMap<>();
        Connection conn = DatabaseConnection.getInstance().getConnection();

        // Total revenue, orders, avg order value
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT COUNT(*) AS cnt, COALESCE(SUM(total_amount),0) AS rev, " +
            "COALESCE(AVG(total_amount),0) AS avg_val FROM orders WHERE payment_status='Paid'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                map.put("totalOrders", rs.getInt("cnt"));
                map.put("totalRevenue", rs.getDouble("rev"));
                map.put("avgOrder", rs.getDouble("avg_val"));
            }
        } catch (SQLException ignored) {}

        // Delivered count
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT COUNT(*) FROM orders WHERE status='Delivered'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) map.put("delivered", rs.getInt(1));
        } catch (SQLException ignored) { map.put("delivered", 0); }

        // Top 5 foods
        List<String[]> topFoods = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT f.name, SUM(oi.quantity) AS qty, " +
            "SUM(oi.quantity)*100.0/NULLIF((SELECT SUM(quantity) FROM order_items),0) AS pct " +
            "FROM order_items oi JOIN food f ON oi.food_id=f.food_id " +
            "GROUP BY f.name ORDER BY qty DESC LIMIT 5");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                topFoods.add(new String[]{rs.getString(1), rs.getString(2),
                    String.valueOf(rs.getDouble(3))});
            }
        } catch (SQLException ignored) {}
        map.put("topFoods", topFoods);

        // Status breakdown
        Map<String, Integer> statusMap = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT status, COUNT(*) AS cnt FROM orders GROUP BY status ORDER BY cnt DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) statusMap.put(rs.getString(1), rs.getInt(2));
        } catch (SQLException ignored) {}
        map.put("statusBreakdown", statusMap);

        return map;
    }

    private JPanel metricCard(String label, String value, Color color) {
        Theme.CardPanel p = new Theme.CardPanel(16, false);
        p.setLayout(new GridLayout(2, 1, 0, 6));
        p.setBackground(Theme.GLASS_BG);
        p.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        p.setCustomBorderColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));

        JLabel v = new JLabel(value, SwingConstants.CENTER);
        v.setFont(new Font("Segoe UI", Font.BOLD, 24));
        v.setForeground(color);
        JLabel l = new JLabel(label, SwingConstants.CENTER);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.MUTED);
        p.add(v); p.add(l);
        return p;
    }

    private JPanel topFoodRow(String name, String orders, double pct) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel nameLbl = new JLabel(name);
        nameLbl.setFont(Theme.FONT_BODY_BOLD);
        nameLbl.setForeground(Theme.TEXT);
        nameLbl.setPreferredSize(new Dimension(220, 20));

        // Progress bar
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) Math.min(pct, 100));
        bar.setStringPainted(false);
        bar.setBackground(Theme.BG);
        bar.setForeground(Theme.ORANGE);
        bar.setBorderPainted(false);

        JLabel ordLbl = new JLabel(orders);
        ordLbl.setFont(Theme.FONT_SMALL_BOLD);
        ordLbl.setForeground(Theme.MUTED);
        ordLbl.setPreferredSize(new Dimension(80, 20));
        ordLbl.setHorizontalAlignment(SwingConstants.RIGHT);

        p.add(nameLbl, BorderLayout.WEST);
        p.add(bar, BorderLayout.CENTER);
        p.add(ordLbl, BorderLayout.EAST);
        return p;
    }

    private JLabel statusChip(String text, Color color) {
        JLabel l = new JLabel("  " + text + "  ");
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(color);
        l.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
        l.setOpaque(true);
        l.setBorder(new CompoundBorder(
            new LineBorder(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50), 1, true),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        return l;
    }
}
