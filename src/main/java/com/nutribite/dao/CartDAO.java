package com.nutribite.dao;

import com.nutribite.config.DatabaseConnection;
import com.nutribite.model.CartItem;
import com.nutribite.model.Food;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Cart operations.
 * Manages the 'cart' table with JOIN to 'food' for full item details.
 */
public class CartDAO {

    private static final Logger LOGGER = Logger.getLogger(CartDAO.class.getName());

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ── ADD / UPDATE ─────────────────────────────────────────────────────────

    /**
     * Adds a food item to the cart. If the item already exists, increments quantity.
     */
    public boolean addOrIncrement(int userId, int foodId) {
        String sql = "INSERT INTO cart (user_id, food_id, quantity) VALUES (?, ?, 1) " +
                     "ON DUPLICATE KEY UPDATE quantity = quantity + 1";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, foodId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding item to cart", e);
        }
        return false;
    }

    /** Sets an exact quantity for a cart item. */
    public boolean updateQuantity(int userId, int foodId, int quantity) {
        if (quantity <= 0) return removeItem(userId, foodId);
        String sql = "UPDATE cart SET quantity=? WHERE user_id=? AND food_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, userId);
            ps.setInt(3, foodId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating cart quantity", e);
        }
        return false;
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    /**
     * Returns all cart items for a user, with food details eagerly loaded.
     */
    public List<CartItem> findByUser(int userId) {
        List<CartItem> list = new ArrayList<>();
        String sql = "SELECT c.cart_id, c.user_id, c.food_id, c.quantity, " +
                     "f.name, f.description, f.price, f.category, f.calories, " +
                     "f.protein_g, f.carbs_g, f.fat_g, f.is_available, f.stock_qty, " +
                     "f.image_path, f.bmi_suitable " +
                     "FROM cart c JOIN food f ON c.food_id = f.food_id " +
                     "WHERE c.user_id = ? ORDER BY c.added_at";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching cart for user ID: " + userId, e);
        }
        return list;
    }

    /** Returns total number of items (sum of quantities) in a user's cart. */
    public int getCartCount(int userId) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM cart WHERE user_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting cart count", e);
        }
        return 0;
    }

    // ── REMOVE ────────────────────────────────────────────────────────────────

    public boolean removeItem(int userId, int foodId) {
        String sql = "DELETE FROM cart WHERE user_id=? AND food_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, foodId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error removing cart item", e);
        }
        return false;
    }

    /** Clears the entire cart for a user (called after order placement). */
    public boolean clearCart(int userId) {
        return clearCart(userId, conn());
    }

    public boolean clearCart(int userId, Connection conn) {
        String sql = "DELETE FROM cart WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error clearing cart for user ID: " + userId, e);
        }
        return false;
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private CartItem mapRow(ResultSet rs) throws SQLException {
        Food food = new Food();
        food.setFoodId(rs.getInt("food_id"));
        food.setName(rs.getString("name"));
        food.setDescription(rs.getString("description"));
        food.setPrice(rs.getDouble("price"));
        food.setCategory(rs.getString("category"));
        food.setCalories(rs.getInt("calories"));
        food.setProteinG(rs.getDouble("protein_g"));
        food.setCarbsG(rs.getDouble("carbs_g"));
        food.setFatG(rs.getDouble("fat_g"));
        food.setAvailable(rs.getBoolean("is_available"));
        food.setStockQty(rs.getInt("stock_qty"));
        food.setImagePath(rs.getString("image_path"));
        food.setBmiSuitableFromString(rs.getString("bmi_suitable"));

        CartItem item = new CartItem();
        item.setCartId(rs.getInt("cart_id"));
        item.setUserId(rs.getInt("user_id"));
        item.setFoodId(rs.getInt("food_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setFood(food);
        return item;
    }
}
