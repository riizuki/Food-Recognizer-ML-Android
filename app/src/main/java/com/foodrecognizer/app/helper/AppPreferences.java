package com.foodrecognizer.app.helper;

import android.content.Context;
import android.content.SharedPreferences;

import com.foodrecognizer.app.BuildConfig;

/**
 * SharedPreferences helper - demonstrates SharedPreferences usage.
 * Stores user login state, settings, and preferences.
 */
public class AppPreferences {

    private static final String PREF_NAME = "food_recognizer_prefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_NOTIFICATION_ENABLED = "notification_enabled";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_GEMINI_API_KEY = "gemini_api_key";
    private static final String KEY_WEATHER_API_KEY = "weather_api_key";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    private static AppPreferences instance;

    public static synchronized AppPreferences getInstance(Context context) {
        if (instance == null) {
            instance = new AppPreferences(context.getApplicationContext());
        }
        return instance;
    }

    private AppPreferences(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // ===================== LOGIN STATE =====================

    public void setLoggedIn(boolean loggedIn) {
        editor.putBoolean(KEY_IS_LOGGED_IN, loggedIn);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void setUserEmail(String email) {
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public void setUserName(String name) {
        editor.putString(KEY_USER_NAME, name);
        editor.apply();
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    /**
     * Save login session (email + name + logged in state)
     */
    public void saveLoginSession(String email, String name) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_NAME, name);
        editor.apply();
    }

    /**
     * Clear login session on logout
     */
    public void clearLoginSession() {
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.remove(KEY_USER_EMAIL);
        editor.remove(KEY_USER_NAME);
        editor.apply();
    }

    // ===================== SETTINGS =====================

    public void setDarkMode(boolean enabled) {
        editor.putBoolean(KEY_DARK_MODE, enabled);
        editor.apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setNotificationEnabled(boolean enabled) {
        editor.putBoolean(KEY_NOTIFICATION_ENABLED, enabled);
        editor.apply();
    }

    public boolean isNotificationEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATION_ENABLED, true);
    }

    public void setLanguage(String language) {
        editor.putString(KEY_LANGUAGE, language);
        editor.apply();
    }

    public String getLanguage() {
        return prefs.getString(KEY_LANGUAGE, "en");
    }

    // ===================== API KEYS =====================

    public void setGeminiApiKey(String apiKey) {
        editor.putString(KEY_GEMINI_API_KEY, apiKey);
        editor.apply();
    }

    public String getGeminiApiKey() {
        return prefs.getString(KEY_GEMINI_API_KEY, BuildConfig.GEMINI_API_KEY);
    }

    public void setWeatherApiKey(String apiKey) {
        editor.putString(KEY_WEATHER_API_KEY, apiKey);
        editor.apply();
    }

    public String getWeatherApiKey() {
        return prefs.getString(KEY_WEATHER_API_KEY, BuildConfig.WEATHER_API_KEY);
    }
}
