package com.foodrecognizer.app.view;

import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.foodrecognizer.app.R;
import com.foodrecognizer.app.adapter.MealAdapter;
import com.foodrecognizer.app.helper.FirebaseHelper;
import com.foodrecognizer.app.model.FavoriteMeal;
import com.foodrecognizer.app.model.Meal;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * FavoritesActivity - Displays bookmarked recipes stored in Firebase Realtime Database.
 * Allows viewing re-selected recipes and deleting bookmarks.
 */
public class FavoritesActivity extends AppCompatActivity {

    private GridView gvFavorites;
    private TextView tvEmptyFavorites;
    private ProgressBar pbLoading;
    private FirebaseHelper firebaseHelper;
    private MealAdapter adapter;
    private List<FavoriteMeal> favoriteMealsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        firebaseHelper = FirebaseHelper.getInstance();
        favoriteMealsList = new ArrayList<>();

        // Setup Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize UI components
        gvFavorites = findViewById(R.id.gvFavorites);
        tvEmptyFavorites = findViewById(R.id.tvEmptyFavorites);
        pbLoading = findViewById(R.id.pbLoading);

        adapter = new MealAdapter(this, new ArrayList<>());
        gvFavorites.setAdapter(adapter);

        // Click a favorite item to show details
        adapter.setOnMealClickListener(meal -> {
            // Find corresponding FavoriteMeal item to extract stored recipe
            for (FavoriteMeal fav : favoriteMealsList) {
                if (fav.getId().equals(meal.getId())) {
                    showRecipeDialog(fav);
                    break;
                }
            }
        });

        // Load data from Firebase
        loadFavorites();
    }

    private void loadFavorites() {
        pbLoading.setVisibility(View.VISIBLE);
        gvFavorites.setVisibility(View.GONE);
        tvEmptyFavorites.setVisibility(View.GONE);

        firebaseHelper.getFavoritesList(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                pbLoading.setVisibility(View.GONE);
                favoriteMealsList.clear();
                List<Meal> mealsList = new ArrayList<>();

                for (DataSnapshot child : snapshot.getChildren()) {
                    FavoriteMeal fav = child.getValue(FavoriteMeal.class);
                    if (fav != null) {
                        favoriteMealsList.add(fav);
                        // Map FavoriteMeal to Meal to reuse MealAdapter
                        mealsList.add(new Meal(fav.getId(), fav.getFoodName(), fav.getImageUrl()));
                    }
                }

                if (mealsList.isEmpty()) {
                    tvEmptyFavorites.setVisibility(View.VISIBLE);
                    gvFavorites.setVisibility(View.GONE);
                } else {
                    tvEmptyFavorites.setVisibility(View.GONE);
                    gvFavorites.setVisibility(View.VISIBLE);
                    adapter.updateData(mealsList);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                pbLoading.setVisibility(View.GONE);
                Toast.makeText(FavoritesActivity.this, "Failed to load favorites: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showRecipeDialog(FavoriteMeal meal) {
        new AlertDialog.Builder(this)
                .setTitle(meal.getFoodName())
                .setMessage(meal.getRecipe() != null && !meal.getRecipe().isEmpty() ?
                        "🧑‍🍳 CARA MEMBUAT:\n\n" + meal.getRecipe() : "Resep tidak tersedia.")
                .setPositiveButton("Tutup", null)
                .setNegativeButton("Hapus dari Favorit", (dialog, which) -> {
                    firebaseHelper.removeFavorite(meal.getFoodName())
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(FavoritesActivity.this, "Dihapus dari favorit", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(FavoritesActivity.this, "Gagal menghapus", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .show();
    }
}
