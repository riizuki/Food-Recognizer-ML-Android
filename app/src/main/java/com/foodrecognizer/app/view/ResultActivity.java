package com.foodrecognizer.app.view;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.foodrecognizer.app.R;
import com.foodrecognizer.app.helper.MealApiService;
import com.foodrecognizer.app.model.ClassificationResult;
import com.foodrecognizer.app.model.NutritionInfo;
import com.foodrecognizer.app.presenter.ResultPresenter;
import com.foodrecognizer.app.view.contract.ResultContract;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.gson.JsonObject;

import java.io.File;
import java.util.List;

/**
 * Result Activity - shows classification results, nutrition, and recipe.
 * Demonstrates: Intent extras, Activity Lifecycle (onSaveInstanceState),
 * Background threading, CardView, API integration, Implicit Intent (share).
 */
public class ResultActivity extends AppCompatActivity implements ResultContract.View {

    public static final String EXTRA_IMAGE_PATH = "extra_image_path";

    private ResultPresenter presenter;
    private String imagePath;

    // Views
    private FrameLayout loadingOverlay;
    private FrameLayout errorOverlay;
    private LinearLayout contentLayout;
    private TextView tvFoodName, tvConfidence, tvError;
    private ImageView ivResultImage;
    private MaterialCardView cardPrediction, cardNutrition, cardRecipe;
    private LinearLayout nutritionContent, ingredientsContainer, actionButtons;
    private TextView tvRecipeName, tvInstructions;
    private ImageView ivRecipeImage;

    private String currentLabel = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Setup toolbar with back navigation
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize views
        initViews();

        // Get image path from Intent extras
        imagePath = getIntent().getStringExtra(EXTRA_IMAGE_PATH);
        if (imagePath == null || imagePath.isEmpty()) {
            showError("No image provided");
            return;
        }

        // Show image preview
        File imgFile = new File(imagePath);
        if (imgFile.exists()) {
            ivResultImage.setImageBitmap(BitmapFactory.decodeFile(imagePath));
        }

        // Restore state if activity was recreated (Activity Lifecycle)
        if (savedInstanceState != null) {
            currentLabel = savedInstanceState.getString("currentLabel", "");
        }

        // Initialize presenter and start analysis
        presenter = new ResultPresenter(this, this);
        presenter.analyzeImage(imagePath);

        // Setup action button click handlers
        setupButtons();
    }

    // Activity Lifecycle - Save state on rotation
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("currentLabel", currentLabel);
        outState.putString("imagePath", imagePath);
    }

    private void initViews() {
        loadingOverlay = findViewById(R.id.loadingOverlay);
        errorOverlay = findViewById(R.id.errorOverlay);
        contentLayout = findViewById(R.id.contentLayout);
        tvFoodName = findViewById(R.id.tvFoodName);
        tvConfidence = findViewById(R.id.tvConfidence);
        tvError = findViewById(R.id.tvError);
        ivResultImage = findViewById(R.id.ivResultImage);
        cardPrediction = findViewById(R.id.cardPrediction);
        cardNutrition = findViewById(R.id.cardNutrition);
        cardRecipe = findViewById(R.id.cardRecipe);
        nutritionContent = findViewById(R.id.nutritionContent);
        ingredientsContainer = findViewById(R.id.ingredientsContainer);
        actionButtons = findViewById(R.id.actionButtons);
        tvRecipeName = findViewById(R.id.tvRecipeName);
        tvInstructions = findViewById(R.id.tvInstructions);
        ivRecipeImage = findViewById(R.id.ivRecipeImage);

        MaterialButton btnRetry = findViewById(R.id.btnRetry);
        btnRetry.setOnClickListener(v -> {
            errorOverlay.setVisibility(View.GONE);
            presenter.analyzeImage(imagePath);
        });
    }

    private void setupButtons() {
        MaterialButton btnSaveHistory = findViewById(R.id.btnSaveHistory);
        MaterialButton btnAddFavorite = findViewById(R.id.btnAddFavorite);
        MaterialButton btnShare = findViewById(R.id.btnShare);
        MaterialButton btnWatchVideo = findViewById(R.id.btnWatchVideo);

        btnSaveHistory.setOnClickListener(v -> presenter.saveToHistory(imagePath));
        btnAddFavorite.setOnClickListener(v -> presenter.addToFavorites());

        // Implicit Intent - Share result
        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "I found " + currentLabel + " using Food Recognizer App! 🍔📱");
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

        // Implicit Intent - Watch YouTube video
        btnWatchVideo.setOnClickListener(v -> {
            String searchQuery = currentLabel + " recipe";
            Intent youtubeIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/results?search_query=" + searchQuery));
            startActivity(youtubeIntent);
        });
    }

    // =================== ResultContract.View Implementation ===================

    @Override
    public void showLoading() {
        loadingOverlay.setVisibility(View.VISIBLE);
        errorOverlay.setVisibility(View.GONE);
    }

    @Override
    public void hideLoading() {
        loadingOverlay.setVisibility(View.GONE);
    }

    @Override
    public void showError(String message) {
        loadingOverlay.setVisibility(View.GONE);
        errorOverlay.setVisibility(View.VISIBLE);
        tvError.setText(message);
    }

    @Override
    public void showPrediction(ClassificationResult result) {
        currentLabel = result.getLabel();
        tvFoodName.setText(result.getLabel());
        tvConfidence.setText(result.getScorePercentage());

        // Color confidence based on score
        if (result.getScore() > 0.7) {
            tvConfidence.setTextColor(getColor(R.color.confidence_high));
        } else if (result.getScore() > 0.4) {
            tvConfidence.setTextColor(getColor(R.color.confidence_medium));
        } else {
            tvConfidence.setTextColor(getColor(R.color.confidence_low));
        }

        cardPrediction.setVisibility(View.VISIBLE);
        actionButtons.setVisibility(View.VISIBLE);
    }

    @Override
    public void showNutrition(NutritionInfo nutritionInfo) {
        cardNutrition.setVisibility(View.VISIBLE);
        nutritionContent.removeAllViews();

        addNutritionRow("Calories", nutritionInfo.getCalories());
        addNutritionRow("Carbohydrates", nutritionInfo.getCarbs());
        addNutritionRow("Fat", nutritionInfo.getFat());
        addNutritionRow("Fiber", nutritionInfo.getFiber());
        addNutritionRow("Protein", nutritionInfo.getProtein());
    }

    private void addNutritionRow(String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 8, 0, 8);

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView tvValue = new TextView(this);
        tvValue.setText(value);
        tvValue.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END);

        row.addView(tvLabel);
        row.addView(tvValue);
        nutritionContent.addView(row);
    }

    @Override
    public void showRecipe(JsonObject mealData) {
        cardRecipe.setVisibility(View.VISIBLE);

        if (mealData.has("strMeal") && !mealData.get("strMeal").isJsonNull()) {
            tvRecipeName.setText(mealData.get("strMeal").getAsString());
        }

        // Load recipe image
        if (mealData.has("strMealThumb") && !mealData.get("strMealThumb").isJsonNull()) {
            String thumbUrl = mealData.get("strMealThumb").getAsString();
            ivRecipeImage.setVisibility(View.VISIBLE);
            Glide.with(this).load(thumbUrl).centerCrop().into(ivRecipeImage);
        }

        // Show ingredients
        List<String> ingredients = MealApiService.extractIngredients(mealData);
        ingredientsContainer.removeAllViews();
        for (String ingredient : ingredients) {
            TextView tv = new TextView(this);
            tv.setText(ingredient);
            tv.setPadding(0, 4, 0, 4);
            ingredientsContainer.addView(tv);
        }

        // Show instructions
        if (mealData.has("strInstructions") && !mealData.get("strInstructions").isJsonNull()) {
            tvInstructions.setText(mealData.get("strInstructions").getAsString());
        }
    }

    @Override
    public void showMessage(String message) {
        if (message.startsWith("SHARE:")) {
            // Already handled by button click
            return;
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
