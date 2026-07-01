package com.foodrecognizer.app.view.contract;

import com.foodrecognizer.app.model.ClassificationResult;
import com.foodrecognizer.app.model.NutritionInfo;
import com.google.gson.JsonObject;

/**
 * MVP Contract for Result feature.
 */
public interface ResultContract {

    interface View {
        void showLoading();
        void hideLoading();
        void showError(String message);
        void showPrediction(ClassificationResult result);
        void showNutrition(NutritionInfo nutritionInfo);
        void showRecipe(JsonObject mealData);
        void showMessage(String message);
    }

    interface Presenter {
        void analyzeImage(String imagePath);
        void saveToHistory(String imagePath);
        void addToFavorites();
        void shareResult();
    }
}
