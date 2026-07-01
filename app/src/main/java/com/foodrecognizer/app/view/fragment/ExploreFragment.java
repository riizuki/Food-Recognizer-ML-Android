package com.foodrecognizer.app.view.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ProgressBar;
import android.widget.Toast;

import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.foodrecognizer.app.R;
import com.foodrecognizer.app.adapter.CategoryAdapter;
import com.foodrecognizer.app.model.MealCategory;
import com.foodrecognizer.app.presenter.ExplorePresenter;
import com.foodrecognizer.app.view.CategoryMealsActivity;
import com.foodrecognizer.app.view.contract.ExploreContract;

import java.util.ArrayList;
import java.util.List;

/**
 * Explore Fragment.
 * Displays food categories fetched from MealDB API.
 * Demonstrates: GridView, MealDB API connection, Glide image loading, Event handling, MVP.
 */
public class ExploreFragment extends Fragment implements ExploreContract.View {

    private ExplorePresenter presenter;
    private CategoryAdapter adapter;
    private GridView gvCategories;
    private ProgressBar pbExplore;

    public ExploreFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore, container, false);

        gvCategories = view.findViewById(R.id.gvCategories);
        pbExplore = view.findViewById(R.id.pbExplore);
        EditText etSearch = view.findViewById(R.id.etSearch);

        // Setup Adapter
        adapter = new CategoryAdapter(getContext(), new ArrayList<>());
        gvCategories.setAdapter(adapter);

        // Click handler
        adapter.setOnCategoryClickListener(category -> {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), CategoryMealsActivity.class);
                intent.putExtra(CategoryMealsActivity.EXTRA_CATEGORY_NAME, category.getName());
                startActivity(intent);
            }
        });

        // Setup Presenter
        presenter = new ExplorePresenter(this);

        // TextWatcher for search filter
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                presenter.searchMeals(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Load categories
        presenter.loadCategories();

        return view;
    }

    // =================== ExploreContract.View Implementation ===================

    @Override
    public void showCategories(List<MealCategory> categories) {
        gvCategories.setVisibility(View.VISIBLE);
        adapter.updateData(categories);
    }

    @Override
    public void showLoading() {
        pbExplore.setVisibility(View.VISIBLE);
        gvCategories.setVisibility(View.GONE);
    }

    @Override
    public void hideLoading() {
        pbExplore.setVisibility(View.GONE);
    }

    @Override
    public void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }
}
