package com.foodrecognizer.app.view;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.foodrecognizer.app.R;
import com.foodrecognizer.app.helper.MealApiService;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.gson.JsonObject;

import java.util.List;

/**
 * MealDetailActivity - Menampilkan detail resep makanan secara penuh (full page).
 * Menampilkan gambar makanan, daftar bahan, langkah memasak, dan link video tutorial.
 */
public class MealDetailActivity extends AppCompatActivity {

    public static final String EXTRA_MEAL_NAME = "extra_meal_name";
    public static final String EXTRA_MEAL_THUMB = "extra_meal_thumb";

    private MealApiService mealApiService;

    private LinearLayout layoutLoading;
    private LinearLayout layoutContent;
    private TextView tvIngredients;
    private TextView tvInstructions;
    private MaterialButton btnWatchVideo;

    private String youtubeUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_detail);

        String mealName = getIntent().getStringExtra(EXTRA_MEAL_NAME);
        String mealThumb = getIntent().getStringExtra(EXTRA_MEAL_THUMB);

        if (mealName == null) {
            Toast.makeText(this, "Data makanan tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Setup Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        CollapsingToolbarLayout collapsingToolbar = findViewById(R.id.collapsingToolbar);
        collapsingToolbar.setTitle(mealName);

        // Setup gambar header
        ImageView ivMealImage = findViewById(R.id.ivMealImage);
        if (mealThumb != null && !mealThumb.isEmpty()) {
            Glide.with(this)
                    .load(mealThumb)
                    .centerCrop()
                    .placeholder(R.drawable.ic_food_placeholder)
                    .into(ivMealImage);
        }

        // Initialize views
        layoutLoading = findViewById(R.id.layoutLoading);
        layoutContent = findViewById(R.id.layoutContent);
        tvIngredients = findViewById(R.id.tvIngredients);
        tvInstructions = findViewById(R.id.tvInstructions);
        btnWatchVideo = findViewById(R.id.btnWatchVideo);

        mealApiService = new MealApiService();

        // Buka link YouTube saat tombol ditekan
        btnWatchVideo.setOnClickListener(v -> {
            if (youtubeUrl != null && !youtubeUrl.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl));
                startActivity(intent);
            }
        });

        // Muat detail resep dari API
        fetchRecipeDetail(mealName);
    }

    private void fetchRecipeDetail(String mealName) {
        layoutLoading.setVisibility(View.VISIBLE);
        layoutContent.setVisibility(View.GONE);

        new Thread(() -> {
            try {
                JsonObject detail = mealApiService.searchMeal(mealName);
                if (detail != null) {
                    List<String> ingredients = MealApiService.extractIngredients(detail);
                    String instructions = detail.has("strInstructions")
                            ? detail.get("strInstructions").getAsString()
                            : "Instruksi tidak tersedia.";
                    String videoUrl = MealApiService.getYoutubeUrl(detail);

                    new Handler(Looper.getMainLooper()).post(() -> {
                        showRecipeDetail(ingredients, instructions, videoUrl);
                    });
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        Toast.makeText(this, "Detail resep tidak ditemukan.", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() -> {
                    Toast.makeText(this, "Gagal memuat resep: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        }).start();
    }

    private void showRecipeDetail(List<String> ingredients, String instructions, String videoUrl) {
        layoutLoading.setVisibility(View.GONE);
        layoutContent.setVisibility(View.VISIBLE);

        // Tampilkan daftar bahan
        StringBuilder sbIngredients = new StringBuilder();
        for (String ingredient : ingredients) {
            sbIngredients.append(ingredient).append("\n");
        }
        tvIngredients.setText(sbIngredients.toString().trim());

        // Tampilkan langkah memasak
        tvInstructions.setText(instructions);

        // Tampilkan tombol video jika tersedia
        this.youtubeUrl = videoUrl;
        if (videoUrl != null && !videoUrl.isEmpty()) {
            btnWatchVideo.setVisibility(View.VISIBLE);
        }
    }
}
