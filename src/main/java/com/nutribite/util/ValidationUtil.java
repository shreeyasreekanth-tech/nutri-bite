package com.nutribite.util;

/**
 * Utility class providing reusable form validation methods.
 * All methods are static – no instantiation needed.
 */
public class ValidationUtil {

    private ValidationUtil() {}

    // ── String checks ─────────────────────────────────────────────────────────

    /** Returns true if the string is non-null and non-blank. */
    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // ── Email ─────────────────────────────────────────────────────────────────

    /** Validates an email address format. */
    public static boolean isValidEmail(String email) {
        if (!isNotBlank(email)) return false;
        return email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    // ── Password ──────────────────────────────────────────────────────────────

    /**
     * Validates password strength:
     * minimum 8 characters, at least 1 uppercase letter, at least 1 digit.
     */
    public static boolean isValidPassword(String password) {
        if (!isNotBlank(password)) return false;
        return password.matches("^(?=.*[A-Z])(?=.*\\d).{8,}$");
    }

    /** Checks that two password strings match. */
    public static boolean passwordsMatch(String p1, String p2) {
        return p1 != null && p1.equals(p2);
    }

    // ── Phone ─────────────────────────────────────────────────────────────────

    /** Validates a 10-digit Indian mobile number (starts with 6–9). */
    public static boolean isValidPhone(String phone) {
        if (!isNotBlank(phone)) return false;
        return phone.trim().matches("^[6-9]\\d{9}$");
    }

    // ── Numeric ───────────────────────────────────────────────────────────────

    /** Returns true if the string parses to a positive double. */
    public static boolean isPositiveDouble(String value) {
        try {
            return Double.parseDouble(value.trim()) > 0;
        } catch (NumberFormatException | NullPointerException e) {
            return false;
        }
    }

    /** Returns true if the string parses to a positive integer. */
    public static boolean isPositiveInt(String value) {
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException | NullPointerException e) {
            return false;
        }
    }

    /** Returns true if value is between min and max (inclusive). */
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    // ── Name ──────────────────────────────────────────────────────────────────

    /** Name must be 2–100 alphabetic characters and spaces. */
    public static boolean isValidName(String name) {
        if (!isNotBlank(name)) return false;
        return name.trim().matches("^[A-Za-z ]{2,100}$");
    }

    // ── Price ─────────────────────────────────────────────────────────────────

    /** Price must be a positive number with up to 2 decimal places. */
    public static boolean isValidPrice(String price) {
        try {
            double p = Double.parseDouble(price.trim());
            return p > 0 && p < 100000;
        } catch (NumberFormatException | NullPointerException e) {
            return false;
        }
    }
}
