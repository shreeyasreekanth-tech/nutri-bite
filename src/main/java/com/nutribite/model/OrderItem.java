package com.nutribite.model;

/**
 * Model class representing a single item within an order.
 * Maps to the 'order_items' table in MySQL.
 */
public class OrderItem {

    private int itemId;
    private int orderId;
    private int foodId;
    private String foodName;    // Joined from food table
    private int quantity;
    private double unitPrice;
    private double lineTotal;

    // ── Constructors ─────────────────────────────────────────────────────────

    public OrderItem() {}

    public OrderItem(int foodId, String foodName, int quantity, double unitPrice) {
        this.foodId    = foodId;
        this.foodName  = foodName;
        this.quantity  = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = quantity * unitPrice;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getItemId()                    { return itemId; }
    public void setItemId(int itemId)         { this.itemId = itemId; }

    public int getOrderId()                   { return orderId; }
    public void setOrderId(int orderId)       { this.orderId = orderId; }

    public int getFoodId()                    { return foodId; }
    public void setFoodId(int foodId)         { this.foodId = foodId; }

    public String getFoodName()               { return foodName; }
    public void setFoodName(String name)      { this.foodName = name; }

    public int getQuantity()                  { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.lineTotal = this.quantity * this.unitPrice;
    }

    public double getUnitPrice()              { return unitPrice; }
    public void setUnitPrice(double p) {
        this.unitPrice = p;
        this.lineTotal = this.quantity * this.unitPrice;
    }

    public double getLineTotal()              { return lineTotal; }
    public void setLineTotal(double lt)       { this.lineTotal = lt; }
}
