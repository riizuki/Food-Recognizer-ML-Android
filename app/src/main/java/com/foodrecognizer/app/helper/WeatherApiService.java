package com.foodrecognizer.app.helper;

import com.foodrecognizer.app.model.WeatherData;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * OpenWeatherMap API Service - demonstrates public API integration.
 * Fetches current weather data based on GPS coordinates.
 */
public class WeatherApiService {

    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";
    private final OkHttpClient client;

    public WeatherApiService() {
        client = new OkHttpClient();
    }

    /**
     * Get current weather for a given location.
     * @param latitude GPS latitude
     * @param longitude GPS longitude
     * @param apiKey OpenWeatherMap API key
     * @return WeatherData object or null if failed
     */
    public WeatherData getCurrentWeather(double latitude, double longitude, String apiKey) throws IOException {
        String url = BASE_URL + "?lat=" + latitude + "&lon=" + longitude
                + "&appid=" + apiKey + "&units=metric&lang=id";

        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String jsonStr = response.body().string();
                return parseWeatherResponse(jsonStr);
            }
        }
        return null;
    }

    /**
     * Parse the OpenWeatherMap API response.
     */
    private WeatherData parseWeatherResponse(String jsonStr) {
        try {
            JsonObject json = JsonParser.parseString(jsonStr).getAsJsonObject();

            String cityName = json.get("name").getAsString();

            JsonObject main = json.getAsJsonObject("main");
            double temperature = main.get("temp").getAsDouble();
            int humidity = main.get("humidity").getAsInt();

            JsonObject weather = json.getAsJsonArray("weather").get(0).getAsJsonObject();
            String description = weather.get("description").getAsString();
            String iconCode = weather.get("icon").getAsString();

            JsonObject wind = json.getAsJsonObject("wind");
            double windSpeed = wind.get("speed").getAsDouble();

            WeatherData data = new WeatherData(cityName, temperature, description, iconCode);
            data.setHumidity(humidity);
            data.setWindSpeed(windSpeed);
            return data;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get food suggestions based on weather conditions.
     * Hot weather → cold/refreshing food, Cold weather → warm/hot food.
     */
    public static String[] getHotWeatherFoods() {
        return new String[]{
                "Ice Cream", "Smoothie", "Salad", "Cold Noodles",
                "Frozen Yogurt", "Shaved Ice", "Fresh Juice",
                "Sushi", "Gazpacho", "Fruit Bowl"
        };
    }

    public static String[] getColdWeatherFoods() {
        return new String[]{
                "Ramen", "Soup", "Hot Chocolate", "Curry",
                "Stew", "Porridge", "Hot Tea",
                "Rendang", "Soto", "Bakso"
        };
    }

    public static String[] getMildWeatherFoods() {
        return new String[]{
                "Pasta", "Sandwich", "Fried Rice", "Burger",
                "Pizza", "Nasi Goreng", "Pad Thai",
                "Chicken Curry", "Bibimbap", "Falafel"
        };
    }
}
