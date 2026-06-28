package com.nutribite.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.dao.CartDAO;
import com.nutribite.model.CartItem;
import com.nutribite.model.Order;
import com.nutribite.service.BillGenerator;
import com.nutribite.service.OrderService;
import com.nutribite.util.FormatUtil;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 * Cart panel showing the user's current cart items with quantity controls,
 * totals, and checkout button.
 */
public class CartPanel extends JPanel {

    private final CartDAO    cartDAO    = new CartDAO();
    private final OrderService orderSvc = new OrderService();
    private final DashboardFrame parent;
    private List<CartItem> cartItems;

    private JPanel itemsPanel;
    private JLabel subtotalLbl, gstLbl, totalLbl;
    private JComboBox<String> paymentCombo;

    public CartPanel(DashboardFrame parent) {
        this.parent = parent;
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
        loadCart();
    }

    private void initUI() {
        // Title
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
        
        JLabel title = new JLabel(" My Cart");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        FlatSVGIcon cartIcon = Theme.getIcon("cart.svg", 22, 22);
        if (cartIcon != null) {
            cartIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(cartIcon);
        }

        JButton refreshBtn = new JButton("↻ Refresh");
        refreshBtn.setFont(Theme.FONT_SMALL_BOLD);
        refreshBtn.setBackground(Theme.CARD_BG);
        refreshBtn.setForeground(Theme.MUTED);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> loadCart());
        topBar.add(title, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        // Items area
        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setOpaque(false);
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBorder(null);
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Summary panel (right side)
        JPanel summary = buildSummaryPanel();
        summary.setPreferredSize(new Dimension(320, 0));

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(summary, BorderLayout.EAST);
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.SIDEBAR_BG);
        panel.setBorder(new CompoundBorder(
            new MatteBorder(0, 1, 0, 0, Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));

        JLabel sumTitle = new JLabel("Order Summary");
        sumTitle.setFont(Theme.FONT_SUBTITLE);
        sumTitle.setForeground(Theme.TEXT);

        subtotalLbl = summaryRow();
        gstLbl      = summaryRow();
        totalLbl    = summaryRow();
        totalLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLbl.setForeground(Theme.ORANGE);

        JLabel payLbl = new JLabel("Payment Method");
        payLbl.setFont(Theme.FONT_SMALL_BOLD);
        payLbl.setForeground(Theme.MUTED);
        paymentCombo = new JComboBox<>(new String[]{"Cash", "Card", "UPI", "Wallet"});
        paymentCombo.setBackground(Theme.CARD_BG);
        paymentCombo.setForeground(Theme.TEXT);
        paymentCombo.setFont(Theme.FONT_BODY);
        paymentCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JButton checkoutBtn = new Theme.ModernButton("✓  PLACE ORDER");
        checkoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        checkoutBtn.addActionListener(e -> placeOrder());

        JButton clearBtn = new Theme.ModernButton("Clear Cart", Theme.BG, Theme.BG);
        clearBtn.setForeground(Theme.DANGER);
        clearBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        clearBtn.addActionListener(e -> clearCart());

        panel.add(sumTitle);
        panel.add(Box.createVerticalStrut(20));
        panel.add(summaryLine("Subtotal", subtotalLbl));
        panel.add(Box.createVerticalStrut(8));
        panel.add(summaryLine("GST (5%)", gstLbl));
        panel.add(Box.createVerticalStrut(12));
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER_COLOR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        panel.add(sep);
        panel.add(Box.createVerticalStrut(12));
        panel.add(summaryLine("TOTAL", totalLbl));
        panel.add(Box.createVerticalStrut(24));
        panel.add(payLbl);
        panel.add(Box.createVerticalStrut(6));
        panel.add(paymentCombo);
        panel.add(Box.createVerticalStrut(20));
        panel.add(checkoutBtn);
        panel.add(Box.createVerticalStrut(8));
        panel.add(clearBtn);
        return panel;
    }

    private JPanel summaryLine(String label, JLabel value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_BODY);
        lbl.setForeground(Theme.MUTED);
        row.add(lbl, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private JLabel summaryRow() {
        JLabel l = new JLabel("₹0.00");
        l.setFont(Theme.FONT_BODY_BOLD);
        l.setForeground(Theme.TEXT);
        return l;
    }

    private void loadCart() {
        int userId = SessionManager.getInstance().getCurrentUserId();
        SwingWorker<List<CartItem>, Void> worker = new SwingWorker<>() {
            @Override protected List<CartItem> doInBackground() {
                return cartDAO.findByUser(userId);
            }
            @Override protected void done() {
                try {
                    cartItems = get();
                    renderCart();
                } catch (Exception e) {
                    showError("Could not load cart: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void renderCart() {
        itemsPanel.removeAll();
        if (cartItems == null || cartItems.isEmpty()) {
            JLabel empty = new JLabel("Your cart is empty. Add some healthy food! 🥗", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            empty.setForeground(Theme.MUTED);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            itemsPanel.add(Box.createVerticalStrut(60));
            itemsPanel.add(empty);
            subtotalLbl.setText("₹0.00");
            gstLbl.setText("₹0.00");
            totalLbl.setText("₹0.00");
        } else {
            double subtotal = 0;
            for (CartItem item : cartItems) {
                itemsPanel.add(buildCartRow(item));
                itemsPanel.add(Box.createVerticalStrut(8));
                subtotal += item.getLineTotal();
            }
            double gst   = Math.round(subtotal * 0.05 * 100) / 100.0;
            double total = subtotal + gst;
            subtotalLbl.setText(FormatUtil.formatCurrency(subtotal));
            gstLbl.setText(FormatUtil.formatCurrency(gst));
            totalLbl.setText(FormatUtil.formatCurrency(total));
        }
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    private JPanel buildCartRow(CartItem item) {
        Theme.CardPanel row = new Theme.CardPanel(16, false);
        row.setLayout(new BorderLayout(12, 0));
        row.setBackground(Theme.GLASS_BG);
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        // Mini Food Image
        ImageIcon imgIcon = Theme.loadImage(item.getFood().getImagePath(), 54, 54);
        Theme.ImagePanel imgPanel = new Theme.ImagePanel(imgIcon != null ? imgIcon.getImage() : null, 8);
        imgPanel.setPreferredSize(new Dimension(54, 54));

        JLabel nameLbl = new JLabel(item.getFood().getName());
        nameLbl.setFont(Theme.FONT_BODY_BOLD);
        nameLbl.setForeground(Theme.TEXT);

        JLabel priceLbl = new JLabel(FormatUtil.formatCurrency(item.getFood().getPrice()) + " each");
        priceLbl.setFont(Theme.FONT_SMALL);
        priceLbl.setForeground(Theme.MUTED);

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        infoPanel.setOpaque(false);
        infoPanel.add(nameLbl);
        infoPanel.add(priceLbl);

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(imgPanel);
        leftPanel.add(infoPanel);

        // Quantity controls
        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        qtyPanel.setOpaque(false);

        JButton minusBtn = qtyBtn("−");
        JLabel qtyLbl = new JLabel(String.valueOf(item.getQuantity()), SwingConstants.CENTER);
        qtyLbl.setFont(Theme.FONT_BODY_BOLD);
        qtyLbl.setForeground(Theme.TEXT);
        qtyLbl.setPreferredSize(new Dimension(24, 24));
        JButton plusBtn = qtyBtn("+");

        minusBtn.addActionListener(e -> updateQty(item, item.getQuantity() - 1));
        plusBtn.addActionListener(e -> updateQty(item, item.getQuantity() + 1));

        qtyPanel.add(minusBtn);
        qtyPanel.add(qtyLbl);
        qtyPanel.add(plusBtn);

        JLabel lineTotalLbl = new JLabel(FormatUtil.formatCurrency(item.getLineTotal()));
        lineTotalLbl.setFont(Theme.FONT_BODY_BOLD);
        lineTotalLbl.setForeground(Theme.TEAL);
        lineTotalLbl.setPreferredSize(new Dimension(70, 24));
        lineTotalLbl.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton removeBtn = new JButton();
        removeBtn.setPreferredSize(new Dimension(24, 24));
        removeBtn.setBackground(null);
        removeBtn.setBorderPainted(false);
        removeBtn.setContentAreaFilled(false);
        removeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        FlatSVGIcon trashIcon = Theme.getIcon("delete.svg", 16, 16);
        if (trashIcon != null) {
            trashIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.DANGER));
            removeBtn.setIcon(trashIcon);
        } else {
            removeBtn.setText("✕");
            removeBtn.setFont(Theme.FONT_SMALL_BOLD);
            removeBtn.setForeground(Theme.DANGER);
        }
        removeBtn.addActionListener(e -> removeItem(item));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(qtyPanel);
        rightPanel.add(lineTotalLbl);
        rightPanel.add(removeBtn);

        row.add(leftPanel, BorderLayout.WEST);
        row.add(rightPanel, BorderLayout.EAST);
        return row;
    }

    private void updateQty(CartItem item, int newQty) {
        int userId = SessionManager.getInstance().getCurrentUserId();
        if (newQty <= 0) {
            cartDAO.removeItem(userId, item.getFoodId());
        } else {
            cartDAO.updateQuantity(userId, item.getFoodId(), newQty);
        }
        loadCart();
    }

    private void removeItem(CartItem item) {
        cartDAO.removeItem(SessionManager.getInstance().getCurrentUserId(), item.getFoodId());
        loadCart();
    }

    private void clearCart() {
        int res = JOptionPane.showConfirmDialog(this, "Clear all items from cart?",
            "Clear Cart", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            cartDAO.clearCart(SessionManager.getInstance().getCurrentUserId());
            loadCart();
        }
    }

    private void placeOrder() {
        if (cartItems == null || cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String payMethod = (String) paymentCombo.getSelectedItem();
        int res = JOptionPane.showConfirmDialog(this,
            "Place order with " + cartItems.size() + " item(s)?\nPayment: " + payMethod,
            "Confirm Order", JOptionPane.YES_NO_OPTION);
        if (res != JOptionPane.YES_OPTION) return;

        try {
            Order order = orderSvc.placeOrder(
                SessionManager.getInstance().getCurrentUserId(), cartItems, payMethod);
            // Show bill
            BillGenerator gen = new BillGenerator();
            String bill = gen.generateBillText(orderSvc.getOrderWithItems(order.getOrderId()),
                SessionManager.getInstance().getDisplayName());
            showBill(bill, order.getOrderId());
            loadCart();
        } catch (Exception e) {
            showError("Order failed: " + e.getMessage());
        }
    }

    private void showBill(String billText, int orderId) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Order Confirmed – Bill #" + orderId, true);
        dlg.setSize(520, 520);
        dlg.setLocationRelativeTo(this);

        JTextArea ta = new JTextArea(billText);
        ta.setFont(new Font("Courier New", Font.PLAIN, 12));
        ta.setEditable(false);
        ta.setBackground(Theme.CARD_BG);
        ta.setForeground(Theme.TEXT);
        ta.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(null);

        JButton closeBtn = new Theme.ModernButton("Close");
        closeBtn.addActionListener(e -> dlg.dispose());

        dlg.setLayout(new BorderLayout(0, 8));
        dlg.add(sp, BorderLayout.CENTER);
        
        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrapper.setOpaque(false);
        btnWrapper.add(closeBtn);
        dlg.add(btnWrapper, BorderLayout.SOUTH);
        
        dlg.getContentPane().setBackground(Theme.BG);
        dlg.setVisible(true);
    }

    private JButton qtyBtn(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 12));
                } else {
                    g2.setColor(new Color(255, 255, 255, 4));
                }
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(Theme.TEXT);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(28, 28));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
