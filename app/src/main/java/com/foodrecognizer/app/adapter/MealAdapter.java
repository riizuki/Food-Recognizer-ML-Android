package com.foodrecognizer.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.foodrecognizer.app.R;
import com.foodrecognizer.app.model.Meal;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for CategoryMeals GridView.
 * Reuses item_category layout for showing meals.
 */
public class MealAdapter extends BaseAdapter {

    private final Context context;
    private List<Meal> meals;
    private OnMealClickListener listener;

    public interface OnMealClickListener {
        void onMealClicked(Meal meal);
    }

    public MealAdapter(Context context, List<Meal> meals) {
        this.context = context;
        this.meals = meals != null ? meals : new ArrayList<>();
    }

    public void setOnMealClickListener(OnMealClickListener listener) {
        this.listener = listener;
    }

    public void updateData(List<Meal> newMeals) {
        this.meals = newMeals != null ? newMeals : new ArrayList<>();
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return meals.size();
    }

    @Override
    public Meal getItem(int position) {
        return meals.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
            holder = new ViewHolder();
            holder.ivImage = convertView.findViewById(R.id.ivCategoryImage);
            holder.tvName = convertView.findViewById(R.id.tvCategoryName);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Meal meal = getItem(position);

        holder.tvName.setText(meal.getName());

        // Load image with Glide
        Glide.with(context)
                .load(meal.getThumbUrl())
                .centerCrop()
                .placeholder(R.drawable.ic_food_placeholder)
                .into(holder.ivImage);

        // Click listener
        convertView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMealClicked(meal);
            }
        });

        return convertView;
    }

    private static class ViewHolder {
        ImageView ivImage;
        TextView tvName;
    }
}
