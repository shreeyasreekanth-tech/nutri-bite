package com.nutribite.model;

import java.time.LocalDateTime;

/**
 * Model class representing user feedback for a delivered order.
 * Maps to the 'feedback' table in MySQL.
 */
public class Feedback {

    private int feedbackId;
    private int userId;
    private int orderId;
    private int foodId;
    private String foodName;    // Joined from food table
    private int rating;         // 1–5
    private String reviewText;
    private LocalDateTime createdAt;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Feedback() {
        this.createdAt = LocalDateTime.now();
    }

    public Feedback(int userId, int orderId, int foodId, int rating, String reviewText) {
        this();
        this.userId     = userId;
        this.orderId    = orderId;
        this.foodId     = foodId;
        this.rating     = rating;
        this.reviewText = reviewText;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getFeedbackId()                    { return feedbackId; }
    public void setFeedbackId(int id)             { this.feedbackId = id; }

    public int getUserId()                        { return userId; }
    public void setUserId(int userId)             { this.userId = userId; }

    public int getOrderId()                       { return orderId; }
    public void setOrderId(int orderId)           { this.orderId = orderId; }

    public int getFoodId()                        { return foodId; }
    public void setFoodId(int foodId)             { this.foodId = foodId; }

    public String getFoodName()                   { return foodName; }
    public void setFoodName(String name)          { this.foodName = name; }

    public int getRating()                        { return rating; }
    public void setRating(int rating)             { this.rating = rating; }

    public String getReviewText()                 { return reviewText; }
    public void setReviewText(String text)        { this.reviewText = text; }

    public LocalDateTime getCreatedAt()           { return createdAt; }
    public void setCreatedAt(LocalDateTime t)     { this.createdAt = t; }
}
