package com.nutribite.model;

import java.time.LocalDateTime;

/**
 * Model class representing payment for an order.
 * Maps to the 'payments' table in MySQL.
 */
public class Payment {

    private int paymentId;
    private int orderId;
    private double amount;
    private String paymentMethod;  // Cash, Card, UPI, Wallet
    private String paymentStatus;  // Success, Failed, Pending, Refunded
    private String transactionId;
    private LocalDateTime paymentDate;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Payment() {
        this.paymentMethod = "Cash";
        this.paymentStatus = "Success";
        this.paymentDate   = LocalDateTime.now();
    }

    public Payment(int orderId, double amount, String paymentMethod) {
        this();
        this.orderId       = orderId;
        this.amount        = amount;
        this.paymentMethod = paymentMethod;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getPaymentId()                     { return paymentId; }
    public void setPaymentId(int paymentId)       { this.paymentId = paymentId; }

    public int getOrderId()                       { return orderId; }
    public void setOrderId(int orderId)           { this.orderId = orderId; }

    public double getAmount()                     { return amount; }
    public void setAmount(double amount)          { this.amount = amount; }

    public String getPaymentMethod()              { return paymentMethod; }
    public void setPaymentMethod(String m)        { this.paymentMethod = m; }

    public String getPaymentStatus()              { return paymentStatus; }
    public void setPaymentStatus(String s)        { this.paymentStatus = s; }

    public String getTransactionId()              { return transactionId; }
    public void setTransactionId(String id)       { this.transactionId = id; }

    public LocalDateTime getPaymentDate()         { return paymentDate; }
    public void setPaymentDate(LocalDateTime d)   { this.paymentDate = d; }
}
