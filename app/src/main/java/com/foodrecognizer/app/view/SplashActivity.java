package com.foodrecognizer.app.view;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.AlphaAnimation;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.foodrecognizer.app.R;
import com.foodrecognizer.app.helper.AppPreferences;
import com.foodrecognizer.app.helper.FirebaseHelper;
import com.google.firebase.FirebaseApp;

/**
 * Splash Activity - App entry point.
 * Demonstrates: Activity Lifecycle, Firebase init, Realm init, SharedPreferences check, Animation.
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme settings before super.onCreate/setContentView
        AppPreferences prefs = AppPreferences.getInstance(this);
        if (prefs.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        FirebaseHelper.getInstance(); // Initialize Firebase database and auth helpers with offline storage enabled

        // Fade-in animation for splash center content
        LinearLayout splashCenter = findViewById(R.id.splashCenter);
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(1000);
        splashCenter.startAnimation(fadeIn);

        // Navigate after delay
        new Handler().postDelayed(this::navigateNext, SPLASH_DELAY);
    }

    private void navigateNext() {
        AppPreferences prefs = AppPreferences.getInstance(this);
        Intent intent;

        if (prefs.isLoggedIn()) {
            // User already logged in → go to Main
            intent = new Intent(this, MainActivity.class);
        } else {
            // Not logged in → go to Login
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);
        finish(); // Close splash so user can't go back to it
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Activity Lifecycle demonstration
    }
}
