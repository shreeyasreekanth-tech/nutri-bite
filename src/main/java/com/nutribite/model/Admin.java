package com.nutribite.model;

import java.time.LocalDateTime;

/**
 * Model class representing an administrator account.
 * Maps to the 'admin' table in MySQL.
 */
public class Admin {

    private int adminId;
    private String username;
    private String passwordHash;
    private String email;
    private String fullName;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Admin() {}

    public Admin(String username, String passwordHash, String email, String fullName) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.email        = email;
        this.fullName     = fullName;
        this.createdAt    = LocalDateTime.now();
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getAdminId()                       { return adminId; }
    public void setAdminId(int adminId)           { this.adminId = adminId; }

    public String getUsername()                   { return username; }
    public void setUsername(String username)      { this.username = username; }

    public String getPasswordHash()               { return passwordHash; }
    public void setPasswordHash(String hash)      { this.passwordHash = hash; }

    public String getEmail()                      { return email; }
    public void setEmail(String email)            { this.email = email; }

    public String getFullName()                   { return fullName; }
    public void setFullName(String fullName)      { this.fullName = fullName; }

    public LocalDateTime getCreatedAt()           { return createdAt; }
    public void setCreatedAt(LocalDateTime t)     { this.createdAt = t; }

    public LocalDateTime getLastLogin()           { return lastLogin; }
    public void setLastLogin(LocalDateTime t)     { this.lastLogin = t; }

    @Override
    public String toString() {
        return "Admin{id=" + adminId + ", username='" + username + "'}";
    }
}
