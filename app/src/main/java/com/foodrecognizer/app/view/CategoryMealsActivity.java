package com.foodrecognizer.app.view;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.GridView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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
 * Fetches meals and shows recipes when a meal is clicked.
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

        // Click on single meal to fetch and show recipe
        adapter.setOnMealClickListener(meal -> {
            Toast.makeText(this, "Memuat resep " + meal.getName() + "...", Toast.LENGTH_SHORT).show();
            fetchAndShowRecipe(meal);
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

    private void fetchAndShowRecipe(Meal meal) {
        new Thread(() -> {
            try {
                JsonObject detail = mealApiService.searchMeal(meal.getName());
                if (detail != null) {
                    List<String> ingredients = MealApiService.extractIngredients(detail);
                    String instructions = detail.has("strInstructions") ? detail.get("strInstructions").getAsString() : "Instruksi tidak tersedia.";
                    String youtubeUrl = MealApiService.getYoutubeUrl(detail);

                    new Handler(Looper.getMainLooper()).post(() -> {
                        showRecipeDialog(meal.getName(), ingredients, instructions, youtubeUrl);
                    });
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        Toast.makeText(this, "Detail resep tidak ditemukan.", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() -> {
                    Toast.makeText(this, "Gagal memuat resep.", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showRecipeDialog(String mealName, List<String> ingredients, String instructions, String youtubeUrl) {
        StringBuilder sb = new StringBuilder();
        sb.append("✍️ BAHAN-BAHAN:\n");
        for (String ing : ingredients) {
            sb.append(ing).append("\n");
        }
        sb.append("\n🧑‍🍳 CARA MEMBUAT:\n").append(instructions);
        if (youtubeUrl != null && !youtubeUrl.isEmpty()) {
            sb.append("\n\n🎥 VIDEO TUTORIAL:\n").append(youtubeUrl);
        }

        new AlertDialog.Builder(this)
                .setTitle(mealName)
                .setMessage(sb.toString())
                .setPositiveButton("Tutup", null)
                .show();
    }
}
