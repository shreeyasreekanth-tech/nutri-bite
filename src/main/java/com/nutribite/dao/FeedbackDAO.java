package com.nutribite.dao;

import com.nutribite.config.DatabaseConnection;
import com.nutribite.model.Feedback;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Feedback entity.
 * Handles INSERT and READ operations for the 'feedback' table.
 */
public class FeedbackDAO {

    private static final Logger LOGGER = Logger.getLogger(FeedbackDAO.class.getName());

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    /** Inserts a new feedback record. */
    public boolean insert(Feedback fb) {
        String sql = "INSERT INTO feedback (user_id, order_id, food_id, rating, review_text, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, fb.getUserId());
            ps.setInt(2, fb.getOrderId());
            ps.setInt(3, fb.getFoodId());
            ps.setInt(4, fb.getRating());
            ps.setString(5, fb.getReviewText());
            ps.setTimestamp(6, Timestamp.valueOf(fb.getCreatedAt()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error inserting feedback", e);
        }
        return false;
    }

    /** Returns all feedback for a specific food item, with user names. */
    public List<Feedback> findByFoodId(int foodId) {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT f.*, fd.name AS food_name FROM feedback f " +
                     "JOIN food fd ON f.food_id = fd.food_id " +
                     "WHERE f.food_id = ? ORDER BY f.created_at DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, foodId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching feedback for food ID: " + foodId, e);
        }
        return list;
    }

    /** Returns all feedback given by a specific user. */
    public List<Feedback> findByUserId(int userId) {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT f.*, fd.name AS food_name FROM feedback f " +
                     "JOIN food fd ON f.food_id = fd.food_id " +
                     "WHERE f.user_id = ? ORDER BY f.created_at DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching feedback for user ID: " + userId, e);
        }
        return list;
    }

    /** Returns the average rating for a food item (0 if no feedback). */
    public double getAverageRating(int foodId) {
        String sql = "SELECT COALESCE(AVG(rating), 0) FROM feedback WHERE food_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, foodId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting average rating for food ID: " + foodId, e);
        }
        return 0.0;
    }

    /** Checks if the user has already submitted feedback for this order+food combo. */
    public boolean hasFeedback(int userId, int orderId, int foodId) {
        String sql = "SELECT COUNT(*) FROM feedback WHERE user_id=? AND order_id=? AND food_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, orderId);
            ps.setInt(3, foodId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking feedback existence", e);
        }
        return false;
    }

    private Feedback mapRow(ResultSet rs) throws SQLException {
        Feedback f = new Feedback();
        f.setFeedbackId(rs.getInt("feedback_id"));
        f.setUserId(rs.getInt("user_id"));
        f.setOrderId(rs.getInt("order_id"));
        f.setFoodId(rs.getInt("food_id"));
        f.setFoodName(rs.getString("food_name"));
        f.setRating(rs.getInt("rating"));
        f.setReviewText(rs.getString("review_text"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) f.setCreatedAt(ts.toLocalDateTime());
        return f;
    }
}
