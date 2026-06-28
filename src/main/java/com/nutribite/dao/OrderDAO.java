package com.nutribite.dao;

import com.nutribite.config.DatabaseConnection;
import com.nutribite.model.Order;
import com.nutribite.model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Orders and Order Items.
 * All write operations accept an external Connection for transaction support.
 */
public class OrderDAO {

    private static final Logger LOGGER = Logger.getLogger(OrderDAO.class.getName());

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ── INSERT ────────────────────────────────────────────────────────────────

    /** Inserts a new order and returns the generated order_id. */
    public int insertOrder(Order order, Connection conn) throws SQLException {
        String sql = "INSERT INTO orders (user_id, status, subtotal, gst_amount, " +
                     "total_amount, payment_status, order_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setString(2, order.getStatus());
            ps.setDouble(3, order.getSubtotal());
            ps.setDouble(4, order.getGstAmount());
            ps.setDouble(5, order.getTotalAmount());
            ps.setString(6, order.getPaymentStatus());
            ps.setTimestamp(7, Timestamp.valueOf(order.getOrderDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Failed to insert order – no generated key returned.");
    }

    /** Inserts a single order item record. */
    public void insertOrderItem(OrderItem item, Connection conn) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, food_id, quantity, unit_price, line_total) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getFoodId());
            ps.setInt(3, item.getQuantity());
            ps.setDouble(4, item.getUnitPrice());
            ps.setDouble(5, item.getLineTotal());
            ps.executeUpdate();
        }
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    /** Returns all orders for a user, most recent first. */
    public List<Order> findByUserId(int userId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, u.name AS user_name FROM orders o " +
                     "JOIN users u ON o.user_id = u.user_id " +
                     "WHERE o.user_id = ? ORDER BY o.order_date DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapOrderRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding orders for user: " + userId, e);
        }
        return list;
    }

    /** Returns all orders in the system (for admin). */
    public List<Order> findAll() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, u.name AS user_name FROM orders o " +
                     "JOIN users u ON o.user_id = u.user_id " +
                     "ORDER BY o.order_date DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapOrderRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all orders", e);
        }
        return list;
    }

    /** Returns a single Order with all its OrderItems loaded. */
    public Order findWithItems(int orderId) {
        Order order = findById(orderId);
        if (order == null) return null;
        order.setItems(findOrderItems(orderId));
        return order;
    }

    public Order findById(int orderId) {
        String sql = "SELECT o.*, u.name AS user_name FROM orders o " +
                     "JOIN users u ON o.user_id = u.user_id WHERE o.order_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapOrderRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding order ID: " + orderId, e);
        }
        return null;
    }

    /** Fetches all order items for a given order, with food names. */
    public List<OrderItem> findOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, f.name AS food_name FROM order_items oi " +
                     "JOIN food f ON oi.food_id = f.food_id WHERE oi.order_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setItemId(rs.getInt("item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setFoodId(rs.getInt("food_id"));
                    item.setFoodName(rs.getString("food_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setLineTotal(rs.getDouble("line_total"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching order items for order ID: " + orderId, e);
        }
        return items;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public boolean updateStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status=? WHERE order_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating order status for ID: " + orderId, e);
        }
        return false;
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private Order mapOrderRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setUserId(rs.getInt("user_id"));
        o.setUserName(rs.getString("user_name"));
        o.setStatus(rs.getString("status"));
        o.setSubtotal(rs.getDouble("subtotal"));
        o.setGstAmount(rs.getDouble("gst_amount"));
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("order_date");
        if (ts != null) o.setOrderDate(ts.toLocalDateTime());
        return o;
    }
}
