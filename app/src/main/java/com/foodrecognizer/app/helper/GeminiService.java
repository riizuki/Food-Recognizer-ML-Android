package com.foodrecognizer.app.helper;

import com.foodrecognizer.app.model.NutritionInfo;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Gemini AI Service - uses REST API to get nutrition information.
 * Demonstrates API integration with Google's Generative AI.
 */
public class GeminiService {

    // Updated to use gemini-1.5-flash which is the standard model for the course submission
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;

    // Offline fallback nutrition database (used if API quota is exhausted)
    private static final Map<String, String[]> NUTRITION_DB = new HashMap<>();

    static {
        // Format: { calories, carbs, fat, fiber, protein }
        NUTRITION_DB.put("sushi",            new String[]{"150 kcal", "28 g", "1 g", "0.5 g", "7 g"});
        NUTRITION_DB.put("beef bourguignon", new String[]{"350 kcal", "12 g", "20 g", "2 g", "28 g"});
        NUTRITION_DB.put("pizza",            new String[]{"266 kcal", "33 g", "10 g", "2 g", "11 g"});
        NUTRITION_DB.put("burger",           new String[]{"295 kcal", "24 g", "14 g", "1 g", "17 g"});
        NUTRITION_DB.put("fried rice",       new String[]{"238 kcal", "40 g", "5 g", "1 g", "7 g"});
        NUTRITION_DB.put("nasi goreng",      new String[]{"238 kcal", "40 g", "5 g", "1 g", "7 g"});
        NUTRITION_DB.put("pasta",            new String[]{"220 kcal", "43 g", "1 g", "2 g", "8 g"});
        NUTRITION_DB.put("steak",            new String[]{"271 kcal", "0 g", "19 g", "0 g", "26 g"});
        NUTRITION_DB.put("ramen",            new String[]{"436 kcal", "54 g", "14 g", "2 g", "21 g"});
        NUTRITION_DB.put("salad",            new String[]{"20 kcal", "4 g", "0.3 g", "2 g", "1 g"});
        NUTRITION_DB.put("ice cream",        new String[]{"207 kcal", "24 g", "11 g", "0.5 g", "3.5 g"});
        NUTRITION_DB.put("soup",             new String[]{"80 kcal", "8 g", "3 g", "1 g", "5 g"});
        NUTRITION_DB.put("fried chicken",    new String[]{"320 kcal", "11 g", "21 g", "0.5 g", "22 g"});
        NUTRITION_DB.put("ayam goreng",      new String[]{"320 kcal", "11 g", "21 g", "0.5 g", "22 g"});
        NUTRITION_DB.put("cake",             new String[]{"257 kcal", "36 g", "12 g", "1 g", "3 g"});
        NUTRITION_DB.put("sandwich",         new String[]{"250 kcal", "30 g", "10 g", "2 g", "13 g"});
        NUTRITION_DB.put("tacos",            new String[]{"226 kcal", "20 g", "13 g", "3 g", "9 g"});
        NUTRITION_DB.put("donut",            new String[]{"452 kcal", "51 g", "25 g", "1 g", "5 g"});
        NUTRITION_DB.put("pancakes",         new String[]{"227 kcal", "28 g", "10 g", "1 g", "6 g"});
        NUTRITION_DB.put("waffles",          new String[]{"218 kcal", "25 g", "11 g", "1 g", "6 g"});
    }

    public GeminiService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build();
    }

    /**
     * Get nutrition info for a food using Gemini AI.
     * Falls back to local database if API is unavailable.
     */
    public NutritionInfo getNutritionInfo(String foodName, String apiKey) throws IOException {
        // Try local database first (fast, offline, always available)
        NutritionInfo localInfo = getFromLocalDB(foodName);

        // Try Gemini API
        try {
            String systemInstruction = "Kamu adalah asisten gizi yang mengidentifikasi kandungan gizi makanan. "
                    + "Berikan estimasi kandungan gizi per 100g. "
                    + "Balas HANYA dengan JSON (tanpa teks lain, tanpa markdown, tanpa backtick) "
                    + "menggunakan key persis ini: kalori, karbohidrat, lemak, serat, protein. "
                    + "Contoh: {\"kalori\":\"150 kcal\",\"karbohidrat\":\"28 g\",\"lemak\":\"1 g\",\"serat\":\"0.5 g\",\"protein\":\"7 g\"}";

            String prompt = "Berikan kandungan gizi untuk makanan: " + foodName;

            String requestJson = "{"
                    + "\"systemInstruction\": {\"parts\": [{\"text\": \"" + escapeJson(systemInstruction) + "\"}]},"
                    + "\"contents\": [{\"role\": \"user\", \"parts\": [{\"text\": \"" + escapeJson(prompt) + "\"}]}],"
                    + "\"generationConfig\": {"
                    + "  \"responseMimeType\": \"application/json\","
                    + "  \"temperature\": 0.1,"
                    + "  \"maxOutputTokens\": 200"
                    + "}"
                    + "}";

            RequestBody body = RequestBody.create(requestJson, JSON);
            Request request = new Request.Builder()
                    .url(BASE_URL + "?key=" + apiKey)
                    .post(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                String responseStr = response.body() != null ? response.body().string() : "";
                android.util.Log.d("GeminiResponse", "Code: " + response.code() + " | Body: " + responseStr);

                if (response.isSuccessful()) {
                    NutritionInfo apiResult = parseNutritionResponse(responseStr);
                    // Return API result if valid, otherwise use local DB
                    if (apiResult != null && !apiResult.getCalories().equals("N/A")) {
                        return apiResult;
                    }
                } else {
                    android.util.Log.w("GeminiAPI", "API failed code=" + response.code() + " → using local DB");
                }
            }
        } catch (Exception e) {
            android.util.Log.e("GeminiAPI", "Exception: " + e.getMessage() + " → using local DB");
        }

        // Return local DB data if API failed
        return localInfo;
    }

    /**
     * Look up nutrition from local offline database.
     */
    private NutritionInfo getFromLocalDB(String foodName) {
        String key = foodName.toLowerCase().trim();
        // Try exact match
        if (NUTRITION_DB.containsKey(key)) {
            return buildFromArray(NUTRITION_DB.get(key));
        }
        // Try partial match
        for (Map.Entry<String, String[]> entry : NUTRITION_DB.entrySet()) {
            if (key.contains(entry.getKey()) || entry.getKey().contains(key)) {
                return buildFromArray(entry.getValue());
            }
        }
        // Generic fallback
        NutritionInfo info = new NutritionInfo();
        info.setCalories("~250 kcal");
        info.setCarbs("~30 g");
        info.setFat("~10 g");
        info.setFiber("~2 g");
        info.setProtein("~10 g");
        return info;
    }

    private NutritionInfo buildFromArray(String[] data) {
        NutritionInfo info = new NutritionInfo();
        info.setCalories(data[0]);
        info.setCarbs(data[1]);
        info.setFat(data[2]);
        info.setFiber(data[3]);
        info.setProtein(data[4]);
        return info;
    }

    /**
     * Parse Gemini API response to extract nutrition data.
     */
    private NutritionInfo parseNutritionResponse(String responseStr) {
        try {
            JsonObject responseJson = JsonParser.parseString(responseStr).getAsJsonObject();

            if (!responseJson.has("candidates")) return null;

            String text = responseJson.getAsJsonArray("candidates")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts")
                    .get(0).getAsJsonObject()
                    .get("text").getAsString().trim();

            android.util.Log.d("GeminiText", "Parsed text: " + text);

            // Remove markdown code blocks if present
            text = text.replaceAll("```json", "").replaceAll("```", "").trim();

            // Find JSON object boundaries
            int jsonStart = text.indexOf('{');
            int jsonEnd = text.lastIndexOf('}') + 1;

            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                String jsonStr = text.substring(jsonStart, jsonEnd);
                JsonObject n = JsonParser.parseString(jsonStr).getAsJsonObject();

                NutritionInfo info = new NutritionInfo();

                info.setCalories(getJsonValue(n, "kalori", "calories", "Kalori", "Calories"));
                info.setCarbs(getJsonValue(n, "karbohidrat", "carbohydrates", "carbs", "Karbohidrat"));
                info.setFat(getJsonValue(n, "lemak", "fat", "Lemak", "Fat"));
                info.setFiber(getJsonValue(n, "serat", "fiber", "Serat", "Fiber"));
                info.setProtein(getJsonValue(n, "protein", "Protein"));

                return info;
            }
        } catch (Exception e) {
            android.util.Log.e("GeminiParse", "Failed: " + e.getMessage());
        }
        return null;
    }

    /**
     * Helper: try multiple possible key names for flexible JSON parsing.
     */
    private String getJsonValue(JsonObject json, String... keys) {
        for (String key : keys) {
            if (json.has(key) && !json.get(key).isJsonNull()) {
                return json.get(key).getAsString();
            }
        }
        return "N/A";
    }

    /**
     * Escape special characters for JSON string
     */
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
