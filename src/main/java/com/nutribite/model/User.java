package com.nutribite.model;

import java.time.LocalDateTime;

/**
 * Model class representing a registered user/customer.
 * Maps to the 'users' table in MySQL.
 */
public class User {

    private int userId;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;
    private int age;
    private String gender;
    private double heightCm;
    private double weightKg;
    private double bmiValue;
    private String bmiCategory;
    private LocalDateTime createdAt;
    private boolean isActive;

    // ── Constructors ─────────────────────────────────────────────────────────

    public User() {}

    /** Constructor for registration */
    public User(String name, String email, String phone, String passwordHash,
                int age, String gender, double heightCm, double weightKg) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.age = age;
        this.gender = gender;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getUserId()                    { return userId; }
    public void setUserId(int userId)         { this.userId = userId; }

    public String getName()                   { return name; }
    public void setName(String name)          { this.name = name; }

    public String getEmail()                  { return email; }
    public void setEmail(String email)        { this.email = email; }

    public String getPhone()                  { return phone; }
    public void setPhone(String phone)        { this.phone = phone; }

    public String getPasswordHash()           { return passwordHash; }
    public void setPasswordHash(String h)     { this.passwordHash = h; }

    public int getAge()                       { return age; }
    public void setAge(int age)               { this.age = age; }

    public String getGender()                 { return gender; }
    public void setGender(String gender)      { this.gender = gender; }

    public double getHeightCm()               { return heightCm; }
    public void setHeightCm(double h)         { this.heightCm = h; }

    public double getWeightKg()               { return weightKg; }
    public void setWeightKg(double w)         { this.weightKg = w; }

    public double getBmiValue()               { return bmiValue; }
    public void setBmiValue(double bmi)       { this.bmiValue = bmi; }

    public String getBmiCategory()            { return bmiCategory; }
    public void setBmiCategory(String cat)    { this.bmiCategory = cat; }

    public LocalDateTime getCreatedAt()       { return createdAt; }
    public void setCreatedAt(LocalDateTime t) { this.createdAt = t; }

    public boolean isActive()                 { return isActive; }
    public void setActive(boolean active)     { this.isActive = active; }

    @Override
    public String toString() {
        return "User{id=" + userId + ", name='" + name + "', email='" + email + "'}";
    }
}
