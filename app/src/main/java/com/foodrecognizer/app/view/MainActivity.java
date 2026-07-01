package com.foodrecognizer.app.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.foodrecognizer.app.R;
import com.foodrecognizer.app.view.fragment.ExploreFragment;
import com.foodrecognizer.app.view.fragment.HistoryFragment;
import com.foodrecognizer.app.view.fragment.HomeFragment;
import com.foodrecognizer.app.view.fragment.ProfileFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

/**
 * Main Activity - hosts 4 fragments via BottomNavigationView.
 * Demonstrates: Fragment, BottomNavigationView, MaterialToolbar, Menu, Intent.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply smooth transition during recreation (e.g., theme toggling)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(this::onMenuItemClick);

        // Setup Bottom Navigation
        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(this::onNavItemSelected);

        // Load default fragment (Home)
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
    }

    private boolean onNavItemSelected(@NonNull MenuItem item) {
        Fragment fragment;
        int itemId = item.getItemId();

        if (itemId == R.id.nav_home) {
            fragment = new HomeFragment();
        } else if (itemId == R.id.nav_history) {
            fragment = new HistoryFragment();
        } else if (itemId == R.id.nav_explore) {
            fragment = new ExploreFragment();
        } else if (itemId == R.id.nav_profile) {
            fragment = new ProfileFragment();
        } else {
            return false;
        }

        loadFragment(fragment);
        return true;
    }

    private boolean onMenuItemClick(MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.menu_weather) {
            // Explicit Intent to WeatherFoodActivity
            Intent intent = new Intent(this, WeatherFoodActivity.class);
            startActivity(intent);
            return true;
        }
        return false;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
