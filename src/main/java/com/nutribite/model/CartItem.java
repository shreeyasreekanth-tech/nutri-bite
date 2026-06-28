package com.nutribite.model;

/**
 * Model class representing a cart entry (one food item + quantity for a user).
 * Maps to the 'cart' table in MySQL.
 */
public class CartItem {

    private int cartId;
    private int userId;
    private int foodId;
    private Food food;          // Eagerly loaded food details
    private int quantity;

    // ── Constructors ─────────────────────────────────────────────────────────

    public CartItem() {}

    public CartItem(int userId, Food food, int quantity) {
        this.userId   = userId;
        this.food     = food;
        this.foodId   = food.getFoodId();
        this.quantity = quantity;
    }

    // ── Business Logic ───────────────────────────────────────────────────────

    /** Returns the total price for this line (quantity × price). */
    public double getLineTotal() {
        return food != null ? quantity * food.getPrice() : 0.0;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getCartId()                    { return cartId; }
    public void setCartId(int cartId)         { this.cartId = cartId; }

    public int getUserId()                    { return userId; }
    public void setUserId(int userId)         { this.userId = userId; }

    public int getFoodId()                    { return foodId; }
    public void setFoodId(int foodId)         { this.foodId = foodId; }

    public Food getFood()                     { return food; }
    public void setFood(Food food) {
        this.food = food;
        if (food != null) this.foodId = food.getFoodId();
    }

    public int getQuantity()                  { return quantity; }
    public void setQuantity(int quantity)     { this.quantity = quantity; }
}
