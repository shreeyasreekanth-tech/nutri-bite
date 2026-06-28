package com.nutribite.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.nutribite.dao.FeedbackDAO;
import com.nutribite.dao.OrderDAO;
import com.nutribite.model.Feedback;
import com.nutribite.model.Order;
import com.nutribite.model.OrderItem;
import com.nutribite.util.SessionManager;
import com.nutribite.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 * Feedback panel allowing users to rate and review food items from delivered orders.
 */
public class FeedbackPanel extends JPanel {

    private final FeedbackDAO feedbackDAO = new FeedbackDAO();
    private final OrderDAO    orderDAO    = new OrderDAO();

    public FeedbackPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        
        JLabel title = new JLabel(" Feedback & Ratings");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        FlatSVGIcon feedbackIcon = Theme.getIcon("feedback.svg", 22, 22);
        if (feedbackIcon != null) {
            feedbackIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Theme.ORANGE));
            title.setIcon(feedbackIcon);
        }
        topBar.add(title, BorderLayout.WEST);

        // Load delivered orders to give feedback on
        int userId = SessionManager.getInstance().getCurrentUserId();
        List<Order> orders = orderDAO.findByUserId(userId).stream()
            .filter(o -> Order.STATUS_DELIVERED.equals(o.getStatus()))
            .toList();

        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setOpaque(false);
        scrollContent.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        if (orders.isEmpty()) {
            JLabel empty = new JLabel("No delivered orders yet. Place an order and enjoy healthy food! 🥗",
                SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            empty.setForeground(Theme.MUTED);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            scrollContent.add(Box.createVerticalStrut(60));
            scrollContent.add(empty);
        } else {
            for (Order order : orders) {
                List<OrderItem> items = orderDAO.findOrderItems(order.getOrderId());
                for (OrderItem item : items) {
                    if (!feedbackDAO.hasFeedback(userId, order.getOrderId(), item.getFoodId())) {
                        scrollContent.add(buildFeedbackCard(order, item));
                        scrollContent.add(Box.createVerticalStrut(12));
                    }
                }
            }
        }

        JScrollPane scroll = new JScrollPane(scrollContent);
        scroll.setBorder(null);
        scroll.setBackground(Theme.BG);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildFeedbackCard(Order order, OrderItem item) {
        Theme.CardPanel card = new Theme.CardPanel(16, false);
        card.setLayout(new BorderLayout(16, 0));
        card.setBackground(Theme.GLASS_BG);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 4));
        info.setOpaque(false);
        JLabel foodName = new JLabel(item.getFoodName());
        foodName.setFont(Theme.FONT_SUBTITLE);
        foodName.setForeground(Theme.TEXT);
        JLabel orderLbl = new JLabel("From Order #" + order.getOrderId());
        orderLbl.setFont(Theme.FONT_SMALL);
        orderLbl.setForeground(Theme.MUTED);
        JLabel ratingPrompt = new JLabel("Rate your experience:");
        ratingPrompt.setFont(Theme.FONT_BODY);
        ratingPrompt.setForeground(Theme.MUTED);
        info.add(foodName); info.add(orderLbl); info.add(ratingPrompt);

        // Star selector (1-5)
        JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        ratingPanel.setOpaque(false);
        JButton[] stars = new JButton[5];
        final int[] selectedRating = {0};
        for (int i = 0; i < 5; i++) {
            final int index = i;
            stars[i] = new JButton("★");
            stars[i].setFont(new Font("Segoe UI", Font.PLAIN, 24));
            stars[i].setForeground(Theme.MUTED);
            stars[i].setBackground(null);
            stars[i].setContentAreaFilled(false);
            stars[i].setBorderPainted(false);
            stars[i].setFocusPainted(false);
            stars[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            
            stars[i].addActionListener(ev -> {
                selectedRating[0] = index + 1;
                for (int j = 0; j < 5; j++) {
                    stars[j].setForeground(j <= index ? Theme.ORANGE : Theme.MUTED);
                }
            });
            ratingPanel.add(stars[i]);
        }

        // Review text
        JTextField reviewField = new JTextField();
        reviewField.setFont(Theme.FONT_BODY);
        reviewField.setForeground(Theme.TEXT);
        reviewField.setBackground(Theme.CARD_BG);
        reviewField.setCaretColor(Theme.TEXT);
        reviewField.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        reviewField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Write a short review...");

        JButton submitBtn = new Theme.ModernButton("Submit Feedback");
        submitBtn.setFont(Theme.FONT_SMALL_BOLD);

        int userId = SessionManager.getInstance().getCurrentUserId();
        submitBtn.addActionListener(e -> {
            if (selectedRating[0] == 0) {
                JOptionPane.showMessageDialog(this, "Please select a star rating!", "Rating Required",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            Feedback fb = new Feedback(userId, order.getOrderId(), item.getFoodId(),
                selectedRating[0], reviewField.getText().trim());
            if (feedbackDAO.insert(fb)) {
                card.setVisible(false);
                JOptionPane.showMessageDialog(this, "Thank you for your feedback! 🌟",
                    "Feedback Submitted", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);
        right.add(ratingPanel);
        right.add(Box.createVerticalStrut(8));
        right.add(reviewField);
        right.add(Box.createVerticalStrut(8));
        
        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnWrapper.setOpaque(false);
        btnWrapper.add(submitBtn);
        right.add(btnWrapper);

        card.add(info, BorderLayout.WEST);
        card.add(right, BorderLayout.CENTER);
        return card;
    }
}
