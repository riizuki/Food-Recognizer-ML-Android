package com.foodrecognizer.app.model;

public class MealCategory {
    private String id;
    private String name;
    private String thumbUrl;
    private String description;

    public MealCategory() {}

    public MealCategory(String id, String name, String thumbUrl, String description) {
        this.id = id;
        this.name = name;
        this.thumbUrl = thumbUrl;
        this.description = description;
    }

    // Gett
    public String getId() { return id; }
    public String getName() { return name; }
    public String getThumbUrl() { return thumbUrl; }
    public String getDescription() { return description; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setThumbUrl(String thumbUrl) { this.thumbUrl = thumbUrl; }
    public void setDescription(String description) { this.description = description; }
}
