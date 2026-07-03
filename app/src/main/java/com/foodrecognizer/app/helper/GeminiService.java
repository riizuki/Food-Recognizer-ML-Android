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

    public GeminiService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build();
    }

    /**
     * Get nutrition info for a food using Gemini AI.
     * Returns a placeholder if the API call is unavailable or fails.
     */
    public NutritionInfo getNutritionInfo(String foodName, String apiKey) throws IOException {
        android.util.Log.d("GeminiAPI", "Incoming API Key: " + (apiKey != null ? apiKey.substring(0, Math.min(5, apiKey.length())) + "..." : "null") + " (Length: " + (apiKey != null ? apiKey.length() : 0) + ")");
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
                    if (apiResult != null && !apiResult.getCalories().equals("N/A")) {
                        return apiResult;
                    }
                } else {
                    android.util.Log.w("GeminiAPI", "API failed code=" + response.code());
                }
            }
        } catch (Exception e) {
            android.util.Log.e("GeminiAPI", "Exception: " + e.getMessage());
        }

        // Return placeholder values if API fails
        return getPlaceholderInfo();
    }

    /**
     * Get placeholder values when API call fails
     */
    private NutritionInfo getPlaceholderInfo() {
        NutritionInfo info = new NutritionInfo();
        info.setCalories("Gagal Memuat");
        info.setCarbs("-");
        info.setFat("-");
        info.setFiber("-");
        info.setProtein("-");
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
