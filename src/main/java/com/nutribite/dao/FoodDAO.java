package com.nutribite.dao;

import com.nutribite.config.DatabaseConnection;
import com.nutribite.model.Food;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for the Food entity.
 * Handles all CRUD operations against the 'food' table.
 */
public class FoodDAO {

    private static final Logger LOGGER = Logger.getLogger(FoodDAO.class.getName());

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ── INSERT ────────────────────────────────────────────────────────────────

    public boolean insert(Food food) {
        String sql = "INSERT INTO food (name, description, price, category, calories, " +
                     "protein_g, carbs_g, fat_g, is_available, stock_qty, image_path, bmi_suitable) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setFoodParams(ps, food);
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) food.setFoodId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error inserting food: " + food.getName(), e);
        }
        return false;
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    public Food findById(int foodId) {
        String sql = "SELECT * FROM food WHERE food_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, foodId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding food ID: " + foodId, e);
        }
        return null;
    }

    public List<Food> findAll() {
        return query("SELECT * FROM food ORDER BY category, name");
    }

    public List<Food> findAvailable() {
        return query("SELECT * FROM food WHERE is_available = 1 ORDER BY category, name");
    }

    public List<Food> findByCategory(String category) {
        String sql = "SELECT * FROM food WHERE category = ? AND is_available = 1 ORDER BY name";
        return queryWithParam(sql, category);
    }

    public List<Food> searchByName(String keyword) {
        String sql = "SELECT * FROM food WHERE name LIKE ? AND is_available = 1 ORDER BY name";
        return queryWithParam(sql, "%" + keyword + "%");
    }

    /**
     * Finds food items suitable for a given BMI category.
     * Uses FIND_IN_SET to search the comma-separated bmi_suitable column.
     */
    public List<Food> findByBmiCategory(String bmiCategory) {
        String sql = "SELECT * FROM food WHERE FIND_IN_SET(?, bmi_suitable) > 0 " +
                     "AND is_available = 1 ORDER BY calories ASC";
        return queryWithParam(sql, bmiCategory);
    }

    /** Returns a list of all distinct food categories. */
    public List<String> findAllCategories() {
        List<String> cats = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM food WHERE is_available=1 ORDER BY category";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) cats.add(rs.getString("category"));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching categories", e);
        }
        return cats;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public boolean update(Food food) {
        String sql = "UPDATE food SET name=?, description=?, price=?, category=?, calories=?, " +
                     "protein_g=?, carbs_g=?, fat_g=?, is_available=?, stock_qty=?, " +
                     "image_path=?, bmi_suitable=? WHERE food_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            setFoodParams(ps, food);
            ps.setInt(13, food.getFoodId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating food ID: " + food.getFoodId(), e);
        }
        return false;
    }

    public boolean updateAvailability(int foodId, boolean available) {
        String sql = "UPDATE food SET is_available=? WHERE food_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, foodId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating availability for food ID: " + foodId, e);
        }
        return false;
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public boolean delete(int foodId) {
        String sql = "DELETE FROM food WHERE food_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, foodId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting food ID: " + foodId, e);
        }
        return false;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void setFoodParams(PreparedStatement ps, Food food) throws SQLException {
        ps.setString(1, food.getName());
        ps.setString(2, food.getDescription());
        ps.setDouble(3, food.getPrice());
        ps.setString(4, food.getCategory());
        ps.setInt(5, food.getCalories());
        ps.setDouble(6, food.getProteinG());
        ps.setDouble(7, food.getCarbsG());
        ps.setDouble(8, food.getFatG());
        ps.setBoolean(9, food.isAvailable());
        ps.setInt(10, food.getStockQty());
        ps.setString(11, food.getImagePath());
        ps.setString(12, food.getBmiSuitableAsString());
    }

    private List<Food> query(String sql) {
        List<Food> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error executing query: " + sql, e);
        }
        return list;
    }

    private List<Food> queryWithParam(String sql, String param) {
        List<Food> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error executing parameterized query", e);
        }
        return list;
    }

    private Food mapRow(ResultSet rs) throws SQLException {
        Food f = new Food();
        f.setFoodId(rs.getInt("food_id"));
        f.setName(rs.getString("name"));
        f.setDescription(rs.getString("description"));
        f.setPrice(rs.getDouble("price"));
        f.setCategory(rs.getString("category"));
        f.setCalories(rs.getInt("calories"));
        f.setProteinG(rs.getDouble("protein_g"));
        f.setCarbsG(rs.getDouble("carbs_g"));
        f.setFatG(rs.getDouble("fat_g"));
        f.setAvailable(rs.getBoolean("is_available"));
        f.setStockQty(rs.getInt("stock_qty"));
        f.setImagePath(rs.getString("image_path"));
        f.setBmiSuitableFromString(rs.getString("bmi_suitable"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) f.setCreatedAt(ts.toLocalDateTime());
        return f;
    }
}
