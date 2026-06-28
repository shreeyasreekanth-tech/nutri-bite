package com.nutribite.dao;

import com.nutribite.config.DatabaseConnection;
import com.nutribite.model.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for the User entity.
 * Handles all CRUD operations against the 'users' table.
 */
public class UserDAO {

    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ── INSERT ────────────────────────────────────────────────────────────────

    /**
     * Inserts a new user record and sets the generated user_id on the object.
     *
     * @return true if the insert succeeded
     */
    public boolean insert(User user) {
        String sql = "INSERT INTO users (name, email, phone, password_hash, age, " +
                     "gender, height_cm, weight_kg, created_at, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPasswordHash());
            ps.setInt(5, user.getAge());
            ps.setString(6, user.getGender());
            ps.setDouble(7, user.getHeightCm());
            ps.setDouble(8, user.getWeightKg());
            ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            ps.setBoolean(10, true);

            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) user.setUserId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error inserting user: " + user.getEmail(), e);
        }
        return false;
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ? AND is_active = 1";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding user by email: " + email, e);
        }
        return null;
    }

    public User findById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ? AND is_active = 1";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding user by ID: " + userId, e);
        }
        return null;
    }

    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE is_active = 1 ORDER BY created_at DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) users.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all users", e);
        }
        return users;
    }

    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking email existence", e);
        }
        return false;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public boolean update(User user) {
        String sql = "UPDATE users SET name=?, phone=?, age=?, gender=?, " +
                     "height_cm=?, weight_kg=? WHERE user_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getPhone());
            ps.setInt(3, user.getAge());
            ps.setString(4, user.getGender());
            ps.setDouble(5, user.getHeightCm());
            ps.setDouble(6, user.getWeightKg());
            ps.setInt(7, user.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating user ID: " + user.getUserId(), e);
        }
        return false;
    }

    public boolean updateBMI(int userId, double bmiValue, String bmiCategory) {
        String sql = "UPDATE users SET bmi_value=?, bmi_category=? WHERE user_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setDouble(1, bmiValue);
            ps.setString(2, bmiCategory);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating BMI for user ID: " + userId, e);
        }
        return false;
    }

    public boolean deactivate(int userId) {
        String sql = "UPDATE users SET is_active=0 WHERE user_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deactivating user ID: " + userId, e);
        }
        return false;
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setAge(rs.getInt("age"));
        u.setGender(rs.getString("gender"));
        u.setHeightCm(rs.getDouble("height_cm"));
        u.setWeightKg(rs.getDouble("weight_kg"));
        u.setBmiValue(rs.getDouble("bmi_value"));
        u.setBmiCategory(rs.getString("bmi_category"));
        u.setActive(rs.getBoolean("is_active"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) u.setCreatedAt(ts.toLocalDateTime());
        return u;
    }
}
