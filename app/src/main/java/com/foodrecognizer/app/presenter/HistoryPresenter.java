package com.foodrecognizer.app.presenter;

import androidx.annotation.NonNull;

import com.foodrecognizer.app.helper.AppPreferences;
import com.foodrecognizer.app.helper.FirebaseHelper;
import com.foodrecognizer.app.model.ScanHistory;
import com.foodrecognizer.app.view.contract.HistoryContract;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Presenter for History feature (MVP pattern).
 * Handles real-time synchronization with Firebase Realtime Database.
 */
public class HistoryPresenter implements HistoryContract.Presenter {

    private final HistoryContract.View view;
    private final FirebaseHelper firebaseHelper;
    private final AppPreferences prefs;
    private List<ScanHistory> cachedHistory;

    public HistoryPresenter(HistoryContract.View view, AppPreferences prefs) {
        this.view = view;
        this.firebaseHelper = FirebaseHelper.getInstance();
        this.prefs = prefs;
    }

    @Override
    public void loadHistory() {
        firebaseHelper.getHistoryList(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<ScanHistory> historyList = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    ScanHistory history = child.getValue(ScanHistory.class);
                    if (history != null) {
                        historyList.add(history);
                    }
                }
                // Order by newest scan first
                Collections.reverse(historyList);
                cachedHistory = historyList;

                if (historyList.isEmpty()) {
                    view.showEmptyState();
                } else {
                    view.showHistory(historyList);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                view.showError("Failed to sync history: " + error.getMessage());
            }
        });
    }

    @Override
    public void searchHistory(String query) {
        if (cachedHistory == null) {
            return;
        }

        if (query == null || query.trim().isEmpty()) {
            view.showHistory(cachedHistory);
            return;
        }

        String lowerQuery = query.toLowerCase().trim();
        List<ScanHistory> filteredList = new ArrayList<>();
        for (ScanHistory history : cachedHistory) {
            if (history.getFoodName().toLowerCase().contains(lowerQuery)) {
                filteredList.add(history);
            }
        }

        if (filteredList.isEmpty()) {
            view.showEmptyState();
        } else {
            view.showHistory(filteredList);
        }
    }

    @Override
    public void deleteHistory(String historyId) {
        firebaseHelper.deleteHistoryItem(historyId)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        view.showMessage("History deleted");
                    } else {
                        view.showError("Failed to delete history");
                    }
                });
    }

    @Override
    public void updateNotes(String historyId, String notes) {
        firebaseHelper.updateHistoryNotes(historyId, notes)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        view.showMessage("Notes updated!");
                    } else {
                        view.showError("Failed to update notes");
                    }
                });
    }

    @Override
    public void clearAll() {
        firebaseHelper.clearAllHistory()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        view.showMessage("All history cleared");
                    } else {
                        view.showError("Failed to clear history");
                    }
                });
    }
}
