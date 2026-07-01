package com.foodrecognizer.app.view.contract;

import com.foodrecognizer.app.model.MealCategory;

import java.util.List;

/**
 * MVP Contract for Explore feature.
 */
public interface ExploreContract {

    interface View {
        void showCategories(List<MealCategory> categories);
        void showLoading();
        void hideLoading();
        void showError(String message);
    }

    interface Presenter {
        void loadCategories();
        void searchMeals(String query);
    }
}
