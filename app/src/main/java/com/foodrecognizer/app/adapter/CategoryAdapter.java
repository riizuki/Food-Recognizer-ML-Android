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
import com.foodrecognizer.app.model.MealCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for Explore GridView.
 * Demonstrates BaseAdapter usage for GridView.
 */
public class CategoryAdapter extends BaseAdapter {

    private final Context context;
    private List<MealCategory> categories;
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClicked(MealCategory category);
    }

    public CategoryAdapter(Context context, List<MealCategory> categories) {
        this.context = context;
        this.categories = categories != null ? categories : new ArrayList<>();
    }

    public void setOnCategoryClickListener(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    public void updateData(List<MealCategory> newCategories) {
        this.categories = newCategories != null ? newCategories : new ArrayList<>();
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return categories.size();
    }

    @Override
    public MealCategory getItem(int position) {
        return categories.get(position);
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

        MealCategory category = getItem(position);

        holder.tvName.setText(category.getName());

        // Load category image with Glide
        Glide.with(context)
                .load(category.getThumbUrl())
                .centerCrop()
                .placeholder(R.drawable.ic_food_placeholder)
                .into(holder.ivImage);

        // Event handling - Click listener
        convertView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoryClicked(category);
            }
        });

        return convertView;
    }

    private static class ViewHolder {
        ImageView ivImage;
        TextView tvName;
    }
}
