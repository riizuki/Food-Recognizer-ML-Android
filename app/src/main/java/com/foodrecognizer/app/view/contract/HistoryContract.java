package com.foodrecognizer.app.view.contract;

import com.foodrecognizer.app.model.ScanHistory;

import java.util.List;

/**
 * MVP Contract for History feature.
 */
public interface HistoryContract {

    interface View {
        void showHistory(List<ScanHistory> historyList);
        void showEmptyState();
        void showError(String message);
        void showMessage(String message);
        void refreshList();
    }

    interface Presenter {
        void loadHistory();
        void searchHistory(String query);
        void deleteHistory(String historyId);
        void updateNotes(String historyId, String notes);
        void clearAll();
    }
}
