package com.nutribite.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing a placed order.
 * Maps to the 'orders' table in MySQL.
 */
public class Order {

    // ── Status Constants ─────────────────────────────────────────────────────
    public static final String STATUS_PLACED    = "Placed";
    public static final String STATUS_PREPARING = "Preparing";
    public static final String STATUS_READY     = "Ready";
    public static final String STATUS_DELIVERED = "Delivered";
    public static final String STATUS_CANCELLED = "Cancelled";

    private int orderId;
    private int userId;
    private String userName;          // Joined from users table
    private LocalDateTime orderDate;
    private String status;
    private double subtotal;
    private double gstAmount;
    private double totalAmount;
    private String paymentStatus;
    private String notes;
    private List<OrderItem> items;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Order() {
        this.items = new ArrayList<>();
        this.status = STATUS_PLACED;
        this.paymentStatus = "Pending";
        this.orderDate = LocalDateTime.now();
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getOrderId()                        { return orderId; }
    public void setOrderId(int orderId)            { this.orderId = orderId; }

    public int getUserId()                         { return userId; }
    public void setUserId(int userId)              { this.userId = userId; }

    public String getUserName()                    { return userName; }
    public void setUserName(String name)           { this.userName = name; }

    public LocalDateTime getOrderDate()            { return orderDate; }
    public void setOrderDate(LocalDateTime d)      { this.orderDate = d; }

    public String getStatus()                      { return status; }
    public void setStatus(String status)           { this.status = status; }

    public double getSubtotal()                    { return subtotal; }
    public void setSubtotal(double subtotal)       { this.subtotal = subtotal; }

    public double getGstAmount()                   { return gstAmount; }
    public void setGstAmount(double gst)           { this.gstAmount = gst; }

    public double getTotalAmount()                 { return totalAmount; }
    public void setTotalAmount(double total)       { this.totalAmount = total; }

    public String getPaymentStatus()               { return paymentStatus; }
    public void setPaymentStatus(String ps)        { this.paymentStatus = ps; }

    public String getNotes()                       { return notes; }
    public void setNotes(String notes)             { this.notes = notes; }

    public List<OrderItem> getItems()              { return items; }
    public void setItems(List<OrderItem> items)    { this.items = items; }
    public void addItem(OrderItem item)            { this.items.add(item); }

    @Override
    public String toString() {
        return "Order{id=" + orderId + ", userId=" + userId + ", status='" + status + "', total=" + totalAmount + "}";
    }
}
