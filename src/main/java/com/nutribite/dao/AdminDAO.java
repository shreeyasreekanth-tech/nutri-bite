package com.nutribite.dao;

import com.nutribite.config.DatabaseConnection;
import com.nutribite.model.Admin;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for the Admin entity.
 * Handles authentication and session management for admin accounts.
 */
public class AdminDAO {

    private static final Logger LOGGER = Logger.getLogger(AdminDAO.class.getName());

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    /** Finds an admin by username (used for login). */
    public Admin findByUsername(String username) {
        String sql = "SELECT * FROM admin WHERE username = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding admin: " + username, e);
        }
        return null;
    }

    /** Updates the last_login timestamp for an admin. */
    public void updateLastLogin(int adminId) {
        String sql = "UPDATE admin SET last_login = NOW() WHERE admin_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Could not update last_login for admin ID: " + adminId, e);
        }
    }

    /** Returns total number of registered active users (for admin dashboard). */
    public int getTotalUserCount() {
        String sql = "SELECT COUNT(*) FROM users WHERE is_active=1";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error getting user count", e);
        }
        return 0;
    }

    /** Returns total number of available food items. */
    public int getTotalFoodCount() {
        String sql = "SELECT COUNT(*) FROM food WHERE is_available=1";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error getting food count", e);
        }
        return 0;
    }

    /** Returns number of orders placed today. */
    public int getTodayOrderCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE DATE(order_date) = CURDATE()";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error getting today's order count", e);
        }
        return 0;
    }

    /** Returns total revenue collected today. */
    public double getTodayRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders " +
                     "WHERE DATE(order_date) = CURDATE() AND payment_status='Paid'";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error getting today's revenue", e);
        }
        return 0.0;
    }

    private Admin mapRow(ResultSet rs) throws SQLException {
        Admin a = new Admin();
        a.setAdminId(rs.getInt("admin_id"));
        a.setUsername(rs.getString("username"));
        a.setPasswordHash(rs.getString("password_hash"));
        a.setEmail(rs.getString("email"));
        a.setFullName(rs.getString("full_name"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) a.setCreatedAt(created.toLocalDateTime());
        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) a.setLastLogin(lastLogin.toLocalDateTime());
        return a;
    }
}
