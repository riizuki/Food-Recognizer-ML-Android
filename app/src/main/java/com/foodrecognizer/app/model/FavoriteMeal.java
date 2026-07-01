package com.foodrecognizer.app.model;

import java.util.Date;

/**
 * FavoriteMeal model - represents a user's bookmarked food.
 * Structured as a simple POJO for easy Firebase Database serialization.
 */
public class FavoriteMeal {
    private String id;
    private String foodName;
    private String imageUrl;
    private String category;
    private String recipe;
    private long addedAtTime;

    public FavoriteMeal() {
        // Required for Firebase deserialization
    }

    public FavoriteMeal(String id, String foodName, String imageUrl, String category, String recipe) {
        this.id = id;
        this.foodName = foodName;
        this.imageUrl = imageUrl;
        this.category = category;
        this.recipe = recipe;
        this.addedAtTime = new Date().getTime();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRecipe() {
        return recipe;
    }

    public void setRecipe(String recipe) {
        this.recipe = recipe;
    }

    public long getAddedAtTime() {
        return addedAtTime;
    }

    public void setAddedAtTime(long addedAtTime) {
        this.addedAtTime = addedAtTime;
    }
}
