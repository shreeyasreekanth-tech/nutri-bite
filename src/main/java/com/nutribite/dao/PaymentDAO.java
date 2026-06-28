package com.nutribite.dao;

import com.nutribite.config.DatabaseConnection;
import com.nutribite.model.Payment;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for the Payment entity.
 * Handles INSERT and READ operations for the 'payments' table.
 */
public class PaymentDAO {

    private static final Logger LOGGER = Logger.getLogger(PaymentDAO.class.getName());

    /** Inserts a payment record using an external connection (for transaction support). */
    public boolean insert(Payment payment, Connection conn) throws SQLException {
        String sql = "INSERT INTO payments (order_id, amount, payment_method, " +
                     "payment_status, payment_date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getOrderId());
            ps.setDouble(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMethod());
            ps.setString(4, payment.getPaymentStatus());
            ps.setTimestamp(5, Timestamp.valueOf(payment.getPaymentDate()));
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) payment.setPaymentId(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    /** Finds the payment record for a given order. */
    public Payment findByOrderId(int orderId) {
        String sql = "SELECT * FROM payments WHERE order_id=?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().getConnection()
                                                      .prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Payment p = new Payment();
                    p.setPaymentId(rs.getInt("payment_id"));
                    p.setOrderId(rs.getInt("order_id"));
                    p.setAmount(rs.getDouble("amount"));
                    p.setPaymentMethod(rs.getString("payment_method"));
                    p.setPaymentStatus(rs.getString("payment_status"));
                    p.setTransactionId(rs.getString("transaction_id"));
                    Timestamp ts = rs.getTimestamp("payment_date");
                    if (ts != null) p.setPaymentDate(ts.toLocalDateTime());
                    return p;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding payment for order ID: " + orderId, e);
        }
        return null;
    }
}
