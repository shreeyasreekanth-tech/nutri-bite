package com.nutribite.service;

import com.nutribite.dao.CartDAO;
import com.nutribite.dao.FoodDAO;
import com.nutribite.dao.OrderDAO;
import com.nutribite.dao.PaymentDAO;
import com.nutribite.model.CartItem;
import com.nutribite.model.Order;
import com.nutribite.model.OrderItem;
import com.nutribite.model.Payment;
import com.nutribite.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service class that orchestrates the complete order lifecycle:
 * placement (with DB transaction), status updates, and retrieval.
 */
public class OrderService {

    private static final Logger LOGGER = Logger.getLogger(OrderService.class.getName());
    private static final double GST_RATE = 0.05; // 5%

    private final OrderDAO   orderDAO;
    private final CartDAO    cartDAO;
    private final PaymentDAO paymentDAO;

    public OrderService() {
        this.orderDAO   = new OrderDAO();
        this.cartDAO    = new CartDAO();
        this.paymentDAO = new PaymentDAO();
    }

    // ── Place Order (Transactional) ───────────────────────────────────────────

    /**
     * Places an order from the user's current cart.
     * Uses a DB transaction – either all steps succeed or all are rolled back.
     *
     * @param userId        ID of the logged-in user
     * @param cartItems     Items from the cart
     * @param paymentMethod Selected payment method
     * @return The newly created Order with its assigned ID
     * @throws IllegalStateException if the cart is empty or a DB error occurs
     */
    public Order placeOrder(int userId, List<CartItem> cartItems, String paymentMethod) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalStateException("Cannot place an order with an empty cart.");
        }

        Connection conn = DatabaseConnection.getInstance().getConnection();

        try {
            conn.setAutoCommit(false);

            // 1. Calculate totals
            double subtotal = cartItems.stream()
                .mapToDouble(CartItem::getLineTotal).sum();
            double gst      = Math.round(subtotal * GST_RATE * 100.0) / 100.0;
            double total    = Math.round((subtotal + gst) * 100.0) / 100.0;

            // 2. Build Order object
            Order order = new Order();
            order.setUserId(userId);
            order.setSubtotal(subtotal);
            order.setGstAmount(gst);
            order.setTotalAmount(total);
            order.setStatus(Order.STATUS_PLACED);
            order.setPaymentStatus("Paid");

            // 3. Insert order record → get generated order ID
            int orderId = orderDAO.insertOrder(order, conn);
            order.setOrderId(orderId);

            // 4. Insert order items
            for (CartItem ci : cartItems) {
                OrderItem item = new OrderItem(
                    ci.getFoodId(),
                    ci.getFood().getName(),
                    ci.getQuantity(),
                    ci.getFood().getPrice()
                );
                item.setOrderId(orderId);
                orderDAO.insertOrderItem(item, conn);
            }

            // 5. Insert payment record
            Payment payment = new Payment(orderId, total, paymentMethod);
            paymentDAO.insert(payment, conn);

            // 6. Clear the cart
            cartDAO.clearCart(userId, conn);

            conn.commit();
            LOGGER.info("Order placed successfully. Order ID: " + orderId);
            return order;

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Order placement failed – rolling back", e);
            try { conn.rollback(); } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Rollback failed", ex);
            }
            throw new IllegalStateException("Order placement failed: " + e.getMessage(), e);
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Could not restore auto-commit", e);
            }
        }
    }

    // ── Status Management ─────────────────────────────────────────────────────

    /**
     * Updates the status of an order (admin operation).
     *
     * @param orderId New status string
     * @param status  One of: Placed, Preparing, Ready, Delivered, Cancelled
     * @return true if update was successful
     */
    public boolean updateOrderStatus(int orderId, String status) {
        return orderDAO.updateStatus(orderId, status);
    }

    // ── Retrieval ─────────────────────────────────────────────────────────────

    /** Returns all orders for a specific user (most recent first). */
    public List<Order> getOrdersByUser(int userId) {
        return orderDAO.findByUserId(userId);
    }

    /** Returns all orders in the system (admin view). */
    public List<Order> getAllOrders() {
        return orderDAO.findAll();
    }

    /** Returns a single order with all its OrderItem details. */
    public Order getOrderWithItems(int orderId) {
        return orderDAO.findWithItems(orderId);
    }
}
