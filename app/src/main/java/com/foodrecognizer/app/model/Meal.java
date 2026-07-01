package com.foodrecognizer.app.model;

/**
 * Meal model class - represents a single meal in a category.
 */
public class Meal {
    private final String id;
    private final String name;
    private final String thumbUrl;

    public Meal(String id, String name, String thumbUrl) {
        this.id = id;
        this.name = name;
        this.thumbUrl = thumbUrl;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getThumbUrl() {
        return thumbUrl;
    }
}
