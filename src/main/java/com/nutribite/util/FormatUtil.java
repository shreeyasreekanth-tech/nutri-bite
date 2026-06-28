package com.nutribite.util;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for formatting numbers, currencies, dates, and strings
 * used across NutriBite UI screens and bill generation.
 */
public class FormatUtil {

    private FormatUtil() {}

    private static final DecimalFormat CURRENCY_FMT = new DecimalFormat("₹#,##0.00");
    private static final DecimalFormat DECIMAL_FMT  = new DecimalFormat("#,##0.00");
    private static final DateTimeFormatter DATE_FMT  =
        DateTimeFormatter.ofPattern("dd-MMM-yyyy");
    private static final DateTimeFormatter DATETIME_FMT =
        DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm a");
    private static final DateTimeFormatter TIME_FMT =
        DateTimeFormatter.ofPattern("hh:mm a");

    /** Formats a double as Indian rupee currency: ₹1,249.00 */
    public static String formatCurrency(double amount) {
        return CURRENCY_FMT.format(amount);
    }

    /** Formats a double with 2 decimal places. */
    public static String formatDecimal(double value) {
        return DECIMAL_FMT.format(value);
    }

    /** Formats a LocalDateTime as "28-Jun-2026". */
    public static String formatDate(LocalDateTime dt) {
        return dt != null ? dt.format(DATE_FMT) : "–";
    }

    /** Formats a LocalDateTime as "28-Jun-2026 09:15 AM". */
    public static String formatDateTime(LocalDateTime dt) {
        return dt != null ? dt.format(DATETIME_FMT) : "–";
    }

    /** Formats a LocalDateTime as "09:15 AM". */
    public static String formatTime(LocalDateTime dt) {
        return dt != null ? dt.format(TIME_FMT) : "–";
    }

    /** Generates a human-readable order display ID: NB-20260628-001 */
    public static String formatOrderId(int orderId) {
        LocalDateTime now = LocalDateTime.now();
        return String.format("NB-%04d%02d%02d-%03d",
            now.getYear(), now.getMonthValue(), now.getDayOfMonth(), orderId);
    }

    /** Truncates a string to maxLen and appends "…" if needed. */
    public static String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 1) + "…";
    }

    /** Renders a star rating as Unicode stars, e.g. "★★★★☆" for 4. */
    public static String formatStars(double rating) {
        int full  = (int) Math.round(rating);
        int empty = 5 - full;
        return "★".repeat(Math.max(0, full)) + "☆".repeat(Math.max(0, empty));
    }
}
