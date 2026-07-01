package com.foodrecognizer.app.helper;

import com.foodrecognizer.app.model.MealCategory;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * MealDB API Service - demonstrates HTTP networking and JSON parsing.
 * Uses OkHttp for HTTP requests and Gson for JSON parsing.
 */
public class MealApiService {

    private static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1";
    private final OkHttpClient client;

    public MealApiService() {
        client = new OkHttpClient();
    }

    /**
     * Callback interface for async API calls
     */
    public interface MealCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    /**
     * Search meal by name (returns first match)
     */
    public JsonObject searchMeal(String name) throws IOException {
        String url = BASE_URL + "/search.php?s=" + name;
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String jsonStr = response.body().string();
                JsonObject json = JsonParser.parseString(jsonStr).getAsJsonObject();

                JsonElement mealsElement = json.get("meals");
                if (mealsElement != null && !mealsElement.isJsonNull()) {
                    JsonArray meals = mealsElement.getAsJsonArray();
                    if (meals.size() > 0) {
                        return meals.get(0).getAsJsonObject();
                    }
                }
            }
        }
        return null;
    }

    /**
     * Get all meal categories
     */
    public List<MealCategory> getCategories() throws IOException {
        String url = BASE_URL + "/categories.php";
        Request request = new Request.Builder().url(url).build();
        List<MealCategory> categories = new ArrayList<>();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String jsonStr = response.body().string();
                JsonObject json = JsonParser.parseString(jsonStr).getAsJsonObject();

                JsonArray categoriesArr = json.getAsJsonArray("categories");
                if (categoriesArr != null) {
                    for (int i = 0; i < categoriesArr.size(); i++) {
                        JsonObject cat = categoriesArr.get(i).getAsJsonObject();
                        MealCategory category = new MealCategory(
                                cat.get("idCategory").getAsString(),
                                cat.get("strCategory").getAsString(),
                                cat.get("strCategoryThumb").getAsString(),
                                cat.has("strCategoryDescription") ?
                                        cat.get("strCategoryDescription").getAsString() : ""
                        );
                        categories.add(category);
                    }
                }
            }
        }
        return categories;
    }

    /**
     * Search meals by category name
     */
    public JsonArray getMealsByCategory(String category) throws IOException {
        String url = BASE_URL + "/filter.php?c=" + category;
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String jsonStr = response.body().string();
                JsonObject json = JsonParser.parseString(jsonStr).getAsJsonObject();

                JsonElement mealsElement = json.get("meals");
                if (mealsElement != null && !mealsElement.isJsonNull()) {
                    return mealsElement.getAsJsonArray();
                }
            }
        }
        return null;
    }

    /**
     * Extract ingredients list from a meal JSON object
     */
    public static List<String> extractIngredients(JsonObject meal) {
        List<String> ingredients = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            String ingredientKey = "strIngredient" + i;
            String measureKey = "strMeasure" + i;

            if (meal.has(ingredientKey) && !meal.get(ingredientKey).isJsonNull()) {
                String ingredient = meal.get(ingredientKey).getAsString().trim();
                if (!ingredient.isEmpty()) {
                    String measure = "";
                    if (meal.has(measureKey) && !meal.get(measureKey).isJsonNull()) {
                        measure = meal.get(measureKey).getAsString().trim();
                    }
                    ingredients.add("• " + ingredient + (measure.isEmpty() ? "" : " (" + measure + ")"));
                }
            }
        }
        return ingredients;
    }

    /**
     * Get YouTube video URL from meal data
     */
    public static String getYoutubeUrl(JsonObject meal) {
        if (meal.has("strYoutube") && !meal.get("strYoutube").isJsonNull()) {
            return meal.get("strYoutube").getAsString();
        }
        return null;
    }
}
