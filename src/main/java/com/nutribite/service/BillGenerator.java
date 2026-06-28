package com.nutribite.service;

import com.nutribite.model.Order;
import com.nutribite.model.OrderItem;
import com.nutribite.util.FormatUtil;

/**
 * Service that generates formatted bill text for an Order.
 * Calculates subtotal, GST (5%), and grand total.
 */
public class BillGenerator {

    private static final double GST_RATE   = 0.05;
    private static final int    LINE_WIDTH  = 52;

    /**
     * Generates a formatted bill string for display and printing.
     *
     * @param order The Order object (must have items populated)
     * @param customerName Customer's full name
     * @return Formatted bill as a multi-line String
     */
    public String generateBillText(Order order, String customerName) {
        StringBuilder sb = new StringBuilder();
        String line = "─".repeat(LINE_WIDTH);
        String dblLine = "═".repeat(LINE_WIDTH);

        // Header
        sb.append(dblLine).append("\n");
        sb.append(center("🥗  N U T R I B I T E", LINE_WIDTH)).append("\n");
        sb.append(center("Smart Healthy Food Ordering System", LINE_WIDTH)).append("\n");
        sb.append(center("Ph: +91-9999999999 | nutribite@email.com", LINE_WIDTH)).append("\n");
        sb.append(dblLine).append("\n");

        // Bill info
        sb.append(String.format("%-20s %s\n", "Bill No:", FormatUtil.formatOrderId(order.getOrderId())));
        sb.append(String.format("%-20s %s\n", "Date:", FormatUtil.formatDateTime(order.getOrderDate())));
        sb.append(String.format("%-20s %s\n", "Customer:", customerName));
        sb.append(String.format("%-20s %s\n", "Payment:", order.getPaymentStatus()));
        sb.append(line).append("\n");

        // Column headers
        sb.append(String.format("%-22s %4s %10s %10s\n",
            "Item", "Qty", "Rate", "Amount"));
        sb.append(line).append("\n");

        // Items
        double subtotal = 0;
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                String name = FormatUtil.truncate(item.getFoodName(), 22);
                sb.append(String.format("%-22s %4d %10s %10s\n",
                    name,
                    item.getQuantity(),
                    FormatUtil.formatDecimal(item.getUnitPrice()),
                    FormatUtil.formatDecimal(item.getLineTotal())
                ));
                subtotal += item.getLineTotal();
            }
        }

        sb.append(line).append("\n");

        // Totals
        double gst   = Math.round(subtotal * GST_RATE * 100.0) / 100.0;
        double total = subtotal + gst;

        sb.append(String.format("%-36s %10s\n", "Subtotal:", FormatUtil.formatDecimal(subtotal)));
        sb.append(String.format("%-36s %10s\n", "GST @ 5%:", FormatUtil.formatDecimal(gst)));
        sb.append(dblLine).append("\n");
        sb.append(String.format("%-36s %10s\n", "TOTAL AMOUNT:", FormatUtil.formatCurrency(total)));
        sb.append(dblLine).append("\n");

        // Footer
        sb.append("\n");
        sb.append(center("Thank you for choosing NutriBite!", LINE_WIDTH)).append("\n");
        sb.append(center("Eat Healthy, Stay Healthy 🥗", LINE_WIDTH)).append("\n");
        sb.append(line).append("\n");

        return sb.toString();
    }

    /** Centers a string within a given width. */
    private String center(String text, int width) {
        if (text.length() >= width) return text;
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }

    /** Calculates the bill subtotal from an Order's items. */
    public double calculateSubtotal(Order order) {
        if (order.getItems() == null) return 0;
        return order.getItems().stream()
            .mapToDouble(OrderItem::getLineTotal).sum();
    }

    /** Calculates GST amount (5% of subtotal). */
    public double calculateGST(double subtotal) {
        return Math.round(subtotal * GST_RATE * 100.0) / 100.0;
    }
}
