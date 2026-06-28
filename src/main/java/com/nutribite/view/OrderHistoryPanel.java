package com.nutribite.view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.model.Order;
import com.nutribite.model.OrderItem;
import com.nutribite.service.BillGenerator;
import com.nutribite.service.OrderService;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Panel showing the user's complete order history with status indicators and bill view.
 */
public class OrderHistoryPanel extends JPanel {

    private final OrderService orderService = new OrderService();
    private final DashboardFrame parent;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Order> orders;

    public OrderHistoryPanel(DashboardFrame parent) {
        this.parent = parent;
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
        loadOrders();
    }

    private void initUI() {
        // Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        
        JLabel title = new JLabel(" My Order History");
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
        String[] cols = {"Order ID", "Date", "Items", "Subtotal", "GST", "Total", "Status", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 7; }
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

        TableColumn btnCol = table.getColumnModel().getColumn(7);
        btnCol.setCellRenderer(new ButtonRenderer());
        btnCol.setCellEditor(new ButtonEditor(new JCheckBox(), this));
        btnCol.setPreferredWidth(100);

        // Status column renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.SIDEBAR_BG);
        header.setForeground(Theme.TEXT);
        header.setFont(Theme.FONT_BODY_BOLD);
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.CARD_BG);

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void loadOrders() {
        int userId = SessionManager.getInstance().getCurrentUserId();
        SwingWorker<List<Order>, Void> worker = new SwingWorker<>() {
            @Override protected List<Order> doInBackground() {
                return orderService.getOrdersByUser(userId);
            }
            @Override protected void done() {
                try {
                    orders = get();
                    tableModel.setRowCount(0);
                    for (Order o : orders) {
                        tableModel.addRow(new Object[]{
                            FormatUtil.formatOrderId(o.getOrderId()),
                            FormatUtil.formatDateTime(o.getOrderDate()),
                            "–",
                            FormatUtil.formatCurrency(o.getSubtotal()),
                            FormatUtil.formatCurrency(o.getGstAmount()),
                            FormatUtil.formatCurrency(o.getTotalAmount()),
                            o.getStatus(),
                            "View Bill"
                        });
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(OrderHistoryPanel.this,
                        "Error loading orders: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    void showBillForRow(int row) {
        if (orders == null || row >= orders.size()) return;
        Order order = orderService.getOrderWithItems(orders.get(row).getOrderId());
        BillGenerator gen = new BillGenerator();
        String bill = gen.generateBillText(order, SessionManager.getInstance().getDisplayName());

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Bill – " + FormatUtil.formatOrderId(order.getOrderId()), true);
        dlg.setSize(520, 500);
        dlg.setLocationRelativeTo(this);

        JTextArea ta = new JTextArea(bill);
        ta.setFont(new Font("Courier New", Font.PLAIN, 12));
        ta.setEditable(false);
        ta.setBackground(Theme.CARD_BG);
        ta.setForeground(Theme.TEXT);
        ta.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton close = new Theme.ModernButton("Close");
        close.addActionListener(e -> dlg.dispose());

        dlg.setLayout(new BorderLayout(0, 8));
        dlg.add(new JScrollPane(ta), BorderLayout.CENTER);
        
        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrapper.setOpaque(false);
        btnWrapper.add(close);
        dlg.add(btnWrapper, BorderLayout.SOUTH);
        
        dlg.getContentPane().setBackground(Theme.BG);
        dlg.setVisible(true);
    }

    // ── Custom Renderers / Editors ────────────────────────────────────────────

    static class StatusRenderer extends DefaultTableCellRenderer {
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
    }

    static class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBackground(Theme.ORANGE);
            setForeground(Color.WHITE);
            setFont(Theme.FONT_SMALL_BOLD);
            setBorderPainted(false);
        }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            setText(String.valueOf(v));
            return this;
        }
    }

    static class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private final OrderHistoryPanel panel;
        private int currentRow;

        public ButtonEditor(JCheckBox cb, OrderHistoryPanel panel) {
            super(cb);
            this.panel = panel;
            button = new JButton("View Bill");
            button.setBackground(Theme.ORANGE);
            button.setForeground(Color.WHITE);
            button.setFont(Theme.FONT_SMALL_BOLD);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.addActionListener(e -> {
                fireEditingStopped();
                panel.showBillForRow(currentRow);
            });
        }

        @Override public Component getTableCellEditorComponent(
                JTable t, Object v, boolean sel, int r, int c) {
            currentRow = r;
            return button;
        }

        @Override public Object getCellEditorValue() { return "View Bill"; }
    }
}
