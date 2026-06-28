package com.nutribite.model;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Model class representing a food item in the NutriBite catalog.
 * Maps to the 'food' table in MySQL.
 */
public class Food {

    private int foodId;
    private String name;
    private String description;
    private double price;
    private String category;
    private int calories;
    private double proteinG;
    private double carbsG;
    private double fatG;
    private boolean isAvailable;
    private int stockQty;
    private String imagePath;
    private Set<String> bmiSuitable;
    private LocalDateTime createdAt;
    private double averageRating; // computed from feedback table

    // ── Constructors ─────────────────────────────────────────────────────────

    public Food() {
        this.bmiSuitable = new HashSet<>();
        this.isAvailable = true;
        this.stockQty = 100;
    }

    public Food(String name, String description, double price, String category,
                int calories, double proteinG, double carbsG, double fatG) {
        this();
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.calories = calories;
        this.proteinG = proteinG;
        this.carbsG = carbsG;
        this.fatG = fatG;
    }

    // ── Business Logic ───────────────────────────────────────────────────────

    /**
     * Checks if this food item is recommended for the given BMI category.
     */
    public boolean isSuitableFor(String bmiCategory) {
        return bmiCategory == null || bmiSuitable.isEmpty() || bmiSuitable.contains(bmiCategory);
    }

    /**
     * Parses a comma-separated bmi_suitable string from DB into a Set.
     */
    public void setBmiSuitableFromString(String csv) {
        this.bmiSuitable = new HashSet<>();
        if (csv != null && !csv.isBlank()) {
            Arrays.stream(csv.split(","))
                  .map(String::trim)
                  .forEach(bmiSuitable::add);
        }
    }

    /**
     * Converts the bmiSuitable Set back to a comma-separated String for DB storage.
     */
    public String getBmiSuitableAsString() {
        return String.join(",", bmiSuitable);
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getFoodId()                        { return foodId; }
    public void setFoodId(int foodId)             { this.foodId = foodId; }

    public String getName()                       { return name; }
    public void setName(String name)              { this.name = name; }

    public String getDescription()                { return description; }
    public void setDescription(String d)          { this.description = d; }

    public double getPrice()                      { return price; }
    public void setPrice(double price)            { this.price = price; }

    public String getCategory()                   { return category; }
    public void setCategory(String category)      { this.category = category; }

    public int getCalories()                      { return calories; }
    public void setCalories(int calories)         { this.calories = calories; }

    public double getProteinG()                   { return proteinG; }
    public void setProteinG(double p)             { this.proteinG = p; }

    public double getCarbsG()                     { return carbsG; }
    public void setCarbsG(double c)               { this.carbsG = c; }

    public double getFatG()                       { return fatG; }
    public void setFatG(double f)                 { this.fatG = f; }

    public boolean isAvailable()                  { return isAvailable; }
    public void setAvailable(boolean available)   { this.isAvailable = available; }

    public int getStockQty()                      { return stockQty; }
    public void setStockQty(int qty)              { this.stockQty = qty; }

    public String getImagePath()                  { return imagePath; }
    public void setImagePath(String imagePath)    { this.imagePath = imagePath; }

    public Set<String> getBmiSuitable()           { return bmiSuitable; }
    public void setBmiSuitable(Set<String> s)     { this.bmiSuitable = s; }

    public LocalDateTime getCreatedAt()           { return createdAt; }
    public void setCreatedAt(LocalDateTime t)     { this.createdAt = t; }

    public double getAverageRating()              { return averageRating; }
    public void setAverageRating(double r)        { this.averageRating = r; }

    @Override
    public String toString() {
        return "Food{id=" + foodId + ", name='" + name + "', price=" + price + "}";
    }
}
