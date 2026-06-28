package com.nutribite.service;

import com.nutribite.dao.UserDAO;
import com.nutribite.model.Admin;
import com.nutribite.model.User;
import com.nutribite.util.ValidationUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service class handling all authentication operations:
 * user registration, login, password hashing, admin login.
 */
public class AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());
    private static final int BCRYPT_COST = 12;

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    // ── Registration ─────────────────────────────────────────────────────────

    /**
     * Registers a new user. Hashes the password before saving.
     *
     * @param user User with plain-text password in passwordHash field
     * @return true if registration succeeded
     * @throws IllegalArgumentException if email already exists or inputs invalid
     */
    public boolean registerUser(User user) {
        // Validate uniqueness
        if (userDAO.emailExists(user.getEmail())) {
            throw new IllegalArgumentException("This email address is already registered.");
        }
        // Hash password
        String hashed = hashPassword(user.getPasswordHash());
        user.setPasswordHash(hashed);
        // Insert into DB
        boolean success = userDAO.insert(user);
        if (success) {
            LOGGER.info("New user registered: " + user.getEmail());
        }
        return success;
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    /**
     * Authenticates a user by email and password.
     *
     * @return authenticated User object, or null if credentials are invalid
     */
    public User loginUser(String email, String password) {
        if (!ValidationUtil.isNotBlank(email) || !ValidationUtil.isNotBlank(password)) {
            return null;
        }
        User user = userDAO.findByEmail(email.trim());
        if (user == null) {
            LOGGER.warning("Login failed – email not found: " + email);
            return null;
        }
        if (!verifyPassword(password, user.getPasswordHash())) {
            LOGGER.warning("Login failed – incorrect password for: " + email);
            return null;
        }
        LOGGER.info("User logged in: " + email);
        return user;
    }

    /**
     * Authenticates an administrator.
     *
     * @return Admin object or null
     */
    public Admin loginAdmin(String username, String password) {
        if (!ValidationUtil.isNotBlank(username) || !ValidationUtil.isNotBlank(password)) {
            return null;
        }
        com.nutribite.dao.AdminDAO adminDAO = new com.nutribite.dao.AdminDAO();
        Admin admin = adminDAO.findByUsername(username.trim());
        if (admin == null) {
            LOGGER.warning("Admin login failed – username not found: " + username);
            return null;
        }
        if (!verifyPassword(password, admin.getPasswordHash())) {
            LOGGER.warning("Admin login failed – wrong password: " + username);
            return null;
        }
        adminDAO.updateLastLogin(admin.getAdminId());
        LOGGER.info("Admin logged in: " + username);
        return admin;
    }

    // ── Password Utilities ────────────────────────────────────────────────────

    /**
     * Hashes a plain-text password with BCrypt (cost factor 12).
     */
    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_COST));
    }

    /**
     * Verifies a plain-text password against a BCrypt hash.
     */
    public boolean verifyPassword(String plainPassword, String storedHash) {
        try {
            if (plainPassword == null || storedHash == null) return false;
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Password verification error", e);
            return false;
        }
    }
}
