package com.nutribite.service;

import com.nutribite.dao.FoodDAO;
import com.nutribite.model.Food;

import java.util.List;

/**
 * Engine that maps a BMI category to appropriate food recommendations.
 * Queries the database for food items flagged as suitable for the user's BMI category.
 */
public class RecommendationEngine {

    private final FoodDAO foodDAO;

    public RecommendationEngine() {
        this.foodDAO = new FoodDAO();
    }

    // ── Main Recommendation API ───────────────────────────────────────────────

    /**
     * Returns a list of food items suitable for the given BMI category.
     *
     * @param bmiCategory One of: Underweight, Normal, Overweight, Obese
     * @return List of recommended Food objects (may be empty, never null)
     */
    public List<Food> recommendByCategory(String bmiCategory) {
        if (bmiCategory == null || bmiCategory.isBlank()) {
            return foodDAO.findAll();
        }
        return foodDAO.findByBmiCategory(bmiCategory);
    }

    /**
     * Returns the food category names preferred for the given BMI category.
     * Used to highlight categories in the food catalog.
     */
    public String[] getPreferredFoodCategories(String bmiCategory) {
        if (bmiCategory == null) return new String[]{};
        return switch (bmiCategory) {
            case BMIService.UNDERWEIGHT ->
                new String[]{"Protein Bowls", "Whole Grain Meals",
                             "High-Protein Meals", "Smoothies & Juices"};
            case BMIService.NORMAL ->
                new String[]{"Salads & Greens", "Protein Bowls",
                             "Soups & Broths", "Smoothies & Juices",
                             "Whole Grain Meals"};
            case BMIService.OVERWEIGHT ->
                new String[]{"Salads & Greens", "Soups & Broths",
                             "Smoothies & Juices", "Detox Meals",
                             "Low-Calorie Snacks"};
            case BMIService.OBESE ->
                new String[]{"Soups & Broths", "Detox Meals",
                             "Low-Calorie Snacks"};
            default ->
                new String[]{"Salads & Greens", "Protein Bowls"};
        };
    }

    /**
     * Returns a short recommendation tip based on BMI category.
     */
    public String getRecommendationTip(String bmiCategory) {
        if (bmiCategory == null) return "";
        return switch (bmiCategory) {
            case BMIService.UNDERWEIGHT ->
                "💪 You need more calories. Try high-protein bowls and energy-dense whole grain meals.";
            case BMIService.NORMAL ->
                "✅ Keep it balanced! Enjoy a variety of salads, proteins, and smoothies.";
            case BMIService.OVERWEIGHT ->
                "🥗 Go for low-calorie options! Soups, salads, and detox meals are your friends.";
            case BMIService.OBESE ->
                "🌿 Focus on detox meals and broths. Every healthy choice counts!";
            default -> "Choose wisely for a healthier you!";
        };
    }
}
