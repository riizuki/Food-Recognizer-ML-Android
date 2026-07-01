package com.foodrecognizer.app.model;

/**
 * ScanHistory model - represents a scanned food item.
 * POJO class for Firebase Database serialization.
 */
public class ScanHistory {
    private String id;
    private String userEmail;
    private String foodName;
    private double confidence;
    private String imagePath;
    private String notes;
    private String createdAt;

    public ScanHistory() {
        // Required for Firebase deserialization
    }

    public ScanHistory(String userEmail, String foodName, double confidence, String imagePath) {
        this.userEmail = userEmail;
        this.foodName = foodName;
        this.confidence = confidence;
        this.imagePath = imagePath;
        this.notes = "";
    }

    // Getters
    public String getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public String getFoodName() { return foodName; }
    public double getConfidence() { return confidence; }
    public String getImagePath() { return imagePath; }
    public String getNotes() { return notes; }
    public String getCreatedAt() { return createdAt; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public void setFoodName(String foodName) { this.foodName = foodName; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
