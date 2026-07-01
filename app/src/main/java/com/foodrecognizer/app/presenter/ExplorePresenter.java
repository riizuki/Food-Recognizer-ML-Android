package com.foodrecognizer.app.presenter;

import com.foodrecognizer.app.helper.MealApiService;
import com.foodrecognizer.app.model.MealCategory;
import com.foodrecognizer.app.view.contract.ExploreContract;

import java.util.List;

/**
 * Presenter for Explore feature (MVP pattern).
 * Fetches food categories from MealDB API.
 */
public class ExplorePresenter implements ExploreContract.Presenter {

    private final ExploreContract.View view;
    private final MealApiService mealApiService;
    private List<MealCategory> cachedCategories;

    public ExplorePresenter(ExploreContract.View view) {
        this.view = view;
        this.mealApiService = new MealApiService();
    }

    @Override
    public void loadCategories() {
        view.showLoading();

        new Thread(() -> {
            try {
                List<MealCategory> categories = mealApiService.getCategories();
                // Post to main thread
                android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
                handler.post(() -> {
                    view.hideLoading();
                    if (categories != null && !categories.isEmpty()) {
                        cachedCategories = categories;
                        view.showCategories(categories);
                    } else {
                        view.showError("No categories found");
                    }
                });
            } catch (Exception e) {
                android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
                handler.post(() -> {
                    view.hideLoading();
                    view.showError("Failed to load categories: " + e.getMessage());
                });
            }
        }).start();
    }

    @Override
    public void searchMeals(String query) {
        if (cachedCategories == null || cachedCategories.isEmpty()) {
            return;
        }

        if (query == null || query.trim().isEmpty()) {
            view.showCategories(cachedCategories);
            return;
        }

        String lowerQuery = query.toLowerCase().trim();
        List<MealCategory> filteredList = new java.util.ArrayList<>();
        for (MealCategory category : cachedCategories) {
            if (category.getName().toLowerCase().contains(lowerQuery)) {
                filteredList.add(category);
            }
        }
        view.showCategories(filteredList);
    }
}
