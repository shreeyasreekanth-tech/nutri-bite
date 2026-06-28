package com.nutribite.service;

import java.awt.Color;

/**
 * Service class encapsulating BMI calculation and health classification logic.
 * Follows WHO BMI standards.
 */
public class BMIService {

    // ── Category Constants ───────────────────────────────────────────────────
    public static final String UNDERWEIGHT = "Underweight";
    public static final String NORMAL      = "Normal";
    public static final String OVERWEIGHT  = "Overweight";
    public static final String OBESE       = "Obese";

    // ── BMI Calculation ──────────────────────────────────────────────────────

    /**
     * Calculates BMI from height and weight.
     *
     * @param heightCm Height in centimeters (must be > 0)
     * @param weightKg Weight in kilograms (must be > 0)
     * @return BMI rounded to 1 decimal place
     * @throws IllegalArgumentException if inputs are invalid
     */
    public double calculateBMI(double heightCm, double weightKg) {
        if (heightCm <= 0 || weightKg <= 0) {
            throw new IllegalArgumentException(
                "Height and weight must be positive values."
            );
        }
        double heightM = heightCm / 100.0;
        double bmi = weightKg / (heightM * heightM);
        return Math.round(bmi * 10.0) / 10.0;
    }

    // ── Classification ───────────────────────────────────────────────────────

    /**
     * Returns the WHO BMI category for a given BMI value.
     *
     * @param bmi BMI value
     * @return Category string constant
     */
    public String getBMICategory(double bmi) {
        if (bmi < 18.5)       return UNDERWEIGHT;
        else if (bmi < 25.0)  return NORMAL;
        else if (bmi < 30.0)  return OVERWEIGHT;
        else                  return OBESE;
    }

    /**
     * Returns the AWT Color associated with a BMI category for UI indicators.
     */
    public Color getCategoryColor(String category) {
        return switch (category) {
            case UNDERWEIGHT -> new Color(33, 150, 243);    // Blue
            case NORMAL      -> new Color(76, 175, 80);     // Green
            case OVERWEIGHT  -> new Color(255, 152, 0);     // Orange
            case OBESE       -> new Color(244, 67, 54);     // Red
            default          -> Color.GRAY;
        };
    }

    /**
     * Returns a recommended daily calorie range as {min, max}.
     */
    public int[] getCalorieRange(String category) {
        return switch (category) {
            case UNDERWEIGHT -> new int[]{2500, 3500};
            case NORMAL      -> new int[]{1800, 2200};
            case OVERWEIGHT  -> new int[]{1400, 1800};
            case OBESE       -> new int[]{1200, 1400};
            default          -> new int[]{1800, 2200};
        };
    }

    /**
     * Returns personalised health advice for a BMI category.
     */
    public String getHealthAdvice(String category) {
        return switch (category) {
            case UNDERWEIGHT ->
                "You are underweight. Focus on calorie-dense, nutrient-rich foods.\n" +
                "Include protein bowls, whole grain meals, and healthy smoothies.";
            case NORMAL ->
                "Great job! Your weight is healthy.\n" +
                "Maintain it with a balanced diet and regular exercise.";
            case OVERWEIGHT ->
                "Consider reducing caloric intake.\n" +
                "Focus on salads, soups, smoothies, and cut down on refined carbs.";
            case OBESE ->
                "Please consult a healthcare professional.\n" +
                "Focus on very low-calorie detox meals and soups.";
            default -> "Keep monitoring your health regularly.";
        };
    }

    /**
     * Returns an emoji icon for the BMI category (for UI display).
     */
    public String getCategoryEmoji(String category) {
        return switch (category) {
            case UNDERWEIGHT -> "🔵";
            case NORMAL      -> "🟢";
            case OVERWEIGHT  -> "🟠";
            case OBESE       -> "🔴";
            default          -> "⚪";
        };
    }
}
