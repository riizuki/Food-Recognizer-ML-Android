package com.foodrecognizer.app.presenter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.foodrecognizer.app.helper.AppPreferences;
import com.foodrecognizer.app.helper.Classifier;
import com.foodrecognizer.app.helper.FirebaseHelper;
import com.foodrecognizer.app.helper.GeminiService;
import com.foodrecognizer.app.helper.MealApiService;
import com.foodrecognizer.app.model.ClassificationResult;
import com.foodrecognizer.app.model.NutritionInfo;
import com.foodrecognizer.app.model.ScanHistory;
import com.foodrecognizer.app.view.contract.ResultContract;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.JsonObject;

/**
 * Presenter for Result feature (MVP pattern).
 * Orchestrates TFLite classification, API calls, and saving to Firebase.
 */
public class ResultPresenter implements ResultContract.Presenter {

    private final ResultContract.View view;
    private final Context context;
    private final Classifier classifier;
    private final MealApiService mealApiService;
    private final GeminiService geminiService;
    private final AppPreferences prefs;
    private final FirebaseHelper firebaseHelper;

    private ClassificationResult currentResult;
    private JsonObject currentMealData;

    public ResultPresenter(ResultContract.View view, Context context) {
        this.view = view;
        this.context = context;
        this.classifier = new Classifier();
        this.mealApiService = new MealApiService();
        this.geminiService = new GeminiService();
        this.prefs = AppPreferences.getInstance(context);
        this.firebaseHelper = FirebaseHelper.getInstance();
    }

    @Override
    public void analyzeImage(String imagePath) {
        view.showLoading();

        new Thread(() -> {
            Handler mainHandler = new Handler(Looper.getMainLooper());
            try {
                // Step 1: Inisialisasi klasifikasi gambar lokal
                classifier.initialize(context);

                Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
                if (bitmap == null) {
                    mainHandler.post(() -> view.showError("Failed to load image"));
                    return;
                }

                currentResult = classifier.classify(bitmap);

                // Jika skor akurasi di bawah 50%, langsung tampilkan dan hentikan pencarian lebih lanjut
                if (currentResult.getScore() < 0.50) {
                    mainHandler.post(() -> {
                        view.showPrediction(currentResult);
                        view.hideLoading();
                    });
                    return;
                }

                // Step 2: Cari resep di MealDB secara sinkron di background thread
                JsonObject mealData = null;
                try {
                    mealData = mealApiService.searchMeal(currentResult.getLabel());
                } catch (Exception e) {
                    // Gagal memuat resep secara diam-diam
                }

                // Step 3: Dapatkan estimasi gizi dari Gemini secara sinkron di background thread
                String geminiKey = prefs.getGeminiApiKey();
                NutritionInfo nutrition = null;
                if (geminiKey != null && !geminiKey.isEmpty()) {
                    try {
                        nutrition = geminiService.getNutritionInfo(currentResult.getLabel(), geminiKey);
                    } catch (Exception e) {
                        // Gagal memuat gizi secara diam-diam
                    }
                }

                // Tampilkan hasil secara utuh dan bersamaan ke UI thread setelah semua proses selesai
                final JsonObject finalMealData = mealData;
                final NutritionInfo finalNutrition = nutrition;

                mainHandler.post(() -> {
                    // Tampilkan prediksi makanan
                    view.showPrediction(currentResult);

                    // Tampilkan resep jika ditemukan
                    if (finalMealData != null) {
                        view.showRecipe(finalMealData);
                    }

                    // Tampilkan kandungan gizi dari Gemini (atau placeholder jika gagal)
                    if (finalNutrition != null) {
                        view.showNutrition(finalNutrition);
                    }

                    // Sembunyikan layar loading paling akhir setelah semua siap
                    view.hideLoading();
                });

            } catch (Exception e) {
                mainHandler.post(() -> view.showError("Analysis failed: " + e.getMessage()));
            } finally {
                classifier.close();
            }
        }).start();
    }

    @Override
    public void saveToHistory(String imagePath) {
        if (currentResult == null) {
            view.showMessage("No result to save");
            return;
        }

        ScanHistory history = new ScanHistory(
                prefs.getUserEmail(),
                currentResult.getLabel(),
                currentResult.getScore(),
                imagePath
        );

        firebaseHelper.saveHistory(history);
        view.showMessage("Berhasil disimpan ke riwayat!");
    }

    @Override
    public void addToFavorites() {
        if (currentResult == null) {
            view.showMessage("No result to save");
            return;
        }

        String imageUrl = "";
        String recipe = "";
        if (currentMealData != null) {
            if (currentMealData.has("strMealThumb") && !currentMealData.get("strMealThumb").isJsonNull()) {
                imageUrl = currentMealData.get("strMealThumb").getAsString();
            }
            if (currentMealData.has("strInstructions") && !currentMealData.get("strInstructions").isJsonNull()) {
                recipe = currentMealData.get("strInstructions").getAsString();
            }
        }

        final String finalImageUrl = imageUrl;
        final String finalRecipe = recipe;

        firebaseHelper.isFavorite(currentResult.getLabel(), new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    view.showMessage("Sudah ada di favorit");
                } else {
                    firebaseHelper.addFavorite(currentResult.getLabel(), finalImageUrl, finalRecipe);
                    view.showMessage("Berhasil ditambahkan ke favorit!");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                view.showMessage("Error checking favorites");
            }
        });
    }

    @Override
    public void shareResult() {
        if (currentResult == null) {
            view.showMessage("No result to share");
            return;
        }

        // The View will handle the Intent.ACTION_SEND
        view.showMessage("SHARE:" + currentResult.getLabel() + " (" + currentResult.getScorePercentage() + ")");
    }

    public ClassificationResult getCurrentResult() {
        return currentResult;
    }
}
