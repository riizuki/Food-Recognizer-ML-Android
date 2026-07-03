package com.foodrecognizer.app.view;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.GridView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.foodrecognizer.app.R;
import com.foodrecognizer.app.adapter.MealAdapter;
import com.foodrecognizer.app.helper.MealApiService;
import com.foodrecognizer.app.model.Meal;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * CategoryMealsActivity - Displays meals under a chosen category.
 * Fetches meals and opens MealDetailActivity when a meal is clicked.
 */
public class CategoryMealsActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_NAME = "extra_category_name";

    private GridView gvMeals;
    private ProgressBar pbLoading;
    private MealApiService mealApiService;
    private MealAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_meals);

        String categoryName = getIntent().getStringExtra(EXTRA_CATEGORY_NAME);
        if (categoryName == null) {
            categoryName = "Beef";
        }

        // Setup Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(categoryName);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize UI components
        gvMeals = findViewById(R.id.gvMeals);
        pbLoading = findViewById(R.id.pbLoading);

        mealApiService = new MealApiService();
        adapter = new MealAdapter(this, new ArrayList<>());
        gvMeals.setAdapter(adapter);

        // Klik makanan untuk membuka halaman detail resep (bukan popup)
        adapter.setOnMealClickListener(meal -> {
            Intent intent = new Intent(this, MealDetailActivity.class);
            intent.putExtra(MealDetailActivity.EXTRA_MEAL_NAME, meal.getName());
            intent.putExtra(MealDetailActivity.EXTRA_MEAL_THUMB, meal.getThumbUrl());
            startActivity(intent);
        });

        // Load category meals
        loadMeals(categoryName);
    }

    private void loadMeals(String categoryName) {
        pbLoading.setVisibility(View.VISIBLE);
        gvMeals.setVisibility(View.GONE);

        new Thread(() -> {
            try {
                JsonArray jsonMeals = mealApiService.getMealsByCategory(categoryName);
                List<Meal> mealsList = new ArrayList<>();

                if (jsonMeals != null) {
                    for (int i = 0; i < jsonMeals.size(); i++) {
                        JsonObject obj = jsonMeals.get(i).getAsJsonObject();
                        String id = obj.get("idMeal").getAsString();
                        String name = obj.get("strMeal").getAsString();
                        String thumb = obj.get("strMealThumb").getAsString();
                        mealsList.add(new Meal(id, name, thumb));
                    }
                }

                new Handler(Looper.getMainLooper()).post(() -> {
                    pbLoading.setVisibility(View.GONE);
                    gvMeals.setVisibility(View.VISIBLE);
                    if (!mealsList.isEmpty()) {
                        adapter.updateData(mealsList);
                    } else {
                        Toast.makeText(this, "Tidak ada makanan ditemukan", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() -> {
                    pbLoading.setVisibility(View.GONE);
                    Toast.makeText(this, "Gagal memuat: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
}

