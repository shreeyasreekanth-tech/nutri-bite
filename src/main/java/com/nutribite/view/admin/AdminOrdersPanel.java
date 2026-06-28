package com.nutribite.view.admin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.model.Order;
import com.nutribite.service.OrderService;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Admin panel for viewing and managing all customer orders.
 * Allows changing order status from Placed → Preparing → Ready → Delivered.
 */
public class AdminOrdersPanel extends JPanel {

    private final OrderService orderService = new OrderService();
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Order> orders;

    public AdminOrdersPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
        loadOrders();
    }

    private void initUI() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        JLabel title = new JLabel(" All Orders");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        FlatSVGIcon orderIcon = Theme.getIcon("orders.svg", 22, 22);
        if (orderIcon != null) {
            orderIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(orderIcon);
        }

        JButton refreshBtn = new JButton("↻ Refresh");
        refreshBtn.setFont(Theme.FONT_SMALL_BOLD);
        refreshBtn.setBackground(Theme.CARD_BG);
        refreshBtn.setForeground(Theme.MUTED);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> loadOrders());

        topBar.add(title, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        // Table
        String[] cols = {"Order ID", "Customer", "Date", "Total", "Payment", "Status", "Update Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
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

        // Status column - inline renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, focus, r, c);
                String status = String.valueOf(v);
                Color color = switch (status) {
                    case "Placed"    -> Theme.TEAL;
                    case "Preparing" -> new Color(255, 152, 0);
                    case "Ready"     -> new Color(76, 175, 80);
                    case "Delivered" -> new Color(76, 175, 80);
                    case "Cancelled" -> Theme.DANGER;
                    default          -> Theme.MUTED;
                };
                setForeground(color);
                setFont(Theme.FONT_BODY_BOLD);
                setBackground(Theme.CARD_BG);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        // Update status button column
        TableColumn updateCol = table.getColumnModel().getColumn(6);
        updateCol.setPreferredWidth(130);
        updateCol.setCellRenderer(new AdminFoodPanel.BtnRenderer("Update Status", Theme.ORANGE));
        updateCol.setCellEditor(new AdminFoodPanel.BtnEditor(new JCheckBox(),
            "Update Status", Theme.ORANGE, r -> updateOrderStatus(r)));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.CARD_BG);

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void loadOrders() {
        SwingWorker<List<Order>, Void> worker = new SwingWorker<>() {
            @Override protected List<Order> doInBackground() {
                return orderService.getAllOrders();
            }
            @Override protected void done() {
                try {
                    orders = get();
                    tableModel.setRowCount(0);
                    for (Order o : orders) {
                        tableModel.addRow(new Object[]{
                            FormatUtil.formatOrderId(o.getOrderId()),
                            o.getUserName(),
                            FormatUtil.formatDateTime(o.getOrderDate()),
                            FormatUtil.formatCurrency(o.getTotalAmount()),
                            o.getPaymentStatus(),
                            o.getStatus(),
                            "Update Status"
                        });
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(AdminOrdersPanel.this,
                        "Error loading orders: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void updateOrderStatus(int row) {
        if (orders == null || row >= orders.size()) return;
        Order order = orders.get(row);

        String[] statuses = {Order.STATUS_PLACED, Order.STATUS_PREPARING,
                             Order.STATUS_READY, Order.STATUS_DELIVERED, Order.STATUS_CANCELLED};

        String newStatus = (String) JOptionPane.showInputDialog(this,
            "Update status for Order #" + order.getOrderId() + "\nCurrent: " + order.getStatus(),
            "Update Order Status",
            JOptionPane.QUESTION_MESSAGE, null, statuses, order.getStatus());

        if (newStatus != null && !newStatus.equals(order.getStatus())) {
            if (orderService.updateOrderStatus(order.getOrderId(), newStatus)) {
                loadOrders();
                JOptionPane.showMessageDialog(this,
                    "Order status updated to: " + newStatus, "Updated", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update status.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
