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
        AppPreferences prefs = AppPreferences.getInstance(this);
        if (prefs.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        FirebaseApp.initializeApp(this);
        FirebaseHelper.getInstance(); // Initialize Firebase database and auth helpers with offline storage enabled

        LinearLayout splashCenter = findViewById(R.id.splashCenter);
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(1000);
        splashCenter.startAnimation(fadeIn);

        new Handler().postDelayed(this::navigateNext, SPLASH_DELAY);
    }

    private void navigateNext() {
        AppPreferences prefs = AppPreferences.getInstance(this);
        Intent intent;

        if (prefs.isLoggedIn()) {
            intent = new Intent(this, MainActivity.class);
        } else {
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);
        finish(); // Close splash so user can't go back to it
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
