package com.foodrecognizer.app.model;

public class NutritionInfo {
    private String calories;
    private String carbs;
    private String fat;
    private String fiber;
    private String protein;

    public NutritionInfo() {
        this.calories = "N/A";
        this.carbs = "N/A";
        this.fat = "N/A";
        this.fiber = "N/A";
        this.protein = "N/A";
    }

    public NutritionInfo(String calories, String carbs, String fat, String fiber, String protein) {
        this.calories = calories;
        this.carbs = carbs;
        this.fat = fat;
        this.fiber = fiber;
        this.protein = protein;
    }

    // Getters
    public String getCalories() { return calories; }
    public String getCarbs() { return carbs; }
    public String getFat() { return fat; }
    public String getFiber() { return fiber; }
    public String getProtein() { return protein; }

    // Setters
    public void setCalories(String calories) { this.calories = calories; }
    public void setCarbs(String carbs) { this.carbs = carbs; }
    public void setFat(String fat) { this.fat = fat; }
    public void setFiber(String fiber) { this.fiber = fiber; }
    public void setProtein(String protein) { this.protein = protein; }
}
