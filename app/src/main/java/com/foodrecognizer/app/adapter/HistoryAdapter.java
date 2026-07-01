package com.foodrecognizer.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.foodrecognizer.app.R;
import com.foodrecognizer.app.model.ScanHistory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for History ListView.
 * Demonstrates BaseAdapter usage for ListView.
 */
public class HistoryAdapter extends BaseAdapter {

    private final Context context;
    private List<ScanHistory> historyList;
    private OnHistoryActionListener listener;

    public interface OnHistoryActionListener {
        void onEditNotes(ScanHistory history);
        void onDelete(ScanHistory history);
    }

    public HistoryAdapter(Context context, List<ScanHistory> historyList) {
        this.context = context;
        this.historyList = historyList != null ? historyList : new ArrayList<>();
    }

    public void setOnHistoryActionListener(OnHistoryActionListener listener) {
        this.listener = listener;
    }

    public void updateData(List<ScanHistory> newList) {
        this.historyList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return historyList.size();
    }

    @Override
    public ScanHistory getItem(int position) {
        return historyList.get(position);
    }

    @Override
    public long getItemId(int position) {
        String id = historyList.get(position).getId();
        return id != null ? id.hashCode() : position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
            holder = new ViewHolder();
            holder.ivThumb = convertView.findViewById(R.id.ivHistoryThumb);
            holder.tvName = convertView.findViewById(R.id.tvHistoryName);
            holder.tvConfidence = convertView.findViewById(R.id.tvHistoryConfidence);
            holder.tvDate = convertView.findViewById(R.id.tvHistoryDate);
            holder.tvNotes = convertView.findViewById(R.id.tvHistoryNotes);
            holder.btnEdit = convertView.findViewById(R.id.btnEditNotes);
            holder.btnDelete = convertView.findViewById(R.id.btnDeleteHistory);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ScanHistory history = getItem(position);

        holder.tvName.setText(history.getFoodName());
        holder.tvConfidence.setText(String.format("%.2f%%", history.getConfidence() * 100));
        holder.tvDate.setText(history.getCreatedAt());

        // Show notes if available
        if (history.getNotes() != null && !history.getNotes().isEmpty()) {
            holder.tvNotes.setText(history.getNotes());
            holder.tvNotes.setVisibility(View.VISIBLE);
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }

        // Load image thumbnail
        if (history.getImagePath() != null && !history.getImagePath().isEmpty()) {
            File imgFile = new File(history.getImagePath());
            if (imgFile.exists()) {
                Glide.with(context)
                        .load(imgFile)
                        .centerCrop()
                        .placeholder(R.drawable.ic_food_placeholder)
                        .into(holder.ivThumb);
            }
        }

        // Event Handling - Edit notes button
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditNotes(history);
            }
        });

        // Event Handling - Delete button
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(history);
            }
        });

        return convertView;
    }

    private static class ViewHolder {
        ImageView ivThumb;
        TextView tvName, tvConfidence, tvDate, tvNotes;
        ImageButton btnEdit, btnDelete;
    }
}
