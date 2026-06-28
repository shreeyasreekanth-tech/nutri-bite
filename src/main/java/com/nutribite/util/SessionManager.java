package com.nutribite.util;

import com.nutribite.model.Admin;
import com.nutribite.model.User;

/**
 * Singleton class that manages the application session state.
 * Stores the currently logged-in User or Admin and provides access
 * to session data across all frames and controllers.
 */
public class SessionManager {

    private static SessionManager instance;

    private User  currentUser;
    private Admin currentAdmin;
    private String sessionType; // "USER" or "ADMIN"

    private SessionManager() {}

    /** Returns the singleton instance. */
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // ── User Session ─────────────────────────────────────────────────────────

    public void setCurrentUser(User user) {
        this.currentUser  = user;
        this.currentAdmin = null;
        this.sessionType  = "USER";
    }

    public User getCurrentUser() { return currentUser; }

    public boolean isUserLoggedIn() {
        return "USER".equals(sessionType) && currentUser != null;
    }

    // ── Admin Session ─────────────────────────────────────────────────────────

    public void setCurrentAdmin(Admin admin) {
        this.currentAdmin = admin;
        this.currentUser  = null;
        this.sessionType  = "ADMIN";
    }

    public Admin getCurrentAdmin() { return currentAdmin; }

    public boolean isAdminLoggedIn() {
        return "ADMIN".equals(sessionType) && currentAdmin != null;
    }

    // ── Common ────────────────────────────────────────────────────────────────

    public String getSessionType() { return sessionType; }

    /**
     * Clears all session data. Call on logout.
     */
    public void clearSession() {
        this.currentUser  = null;
        this.currentAdmin = null;
        this.sessionType  = null;
    }

    /** Returns the display name of the logged-in principal. */
    public String getDisplayName() {
        if (isUserLoggedIn())  return currentUser.getName();
        if (isAdminLoggedIn()) return currentAdmin.getFullName();
        return "Guest";
    }

    /** Returns the ID of the currently logged-in user (0 if admin/guest). */
    public int getCurrentUserId() {
        return isUserLoggedIn() ? currentUser.getUserId() : 0;
    }
}
