package com.foodrecognizer.app.view.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.foodrecognizer.app.R;
import com.foodrecognizer.app.adapter.HistoryAdapter;
import com.foodrecognizer.app.helper.AppPreferences;
import com.foodrecognizer.app.model.ScanHistory;
import com.foodrecognizer.app.presenter.HistoryPresenter;
import com.foodrecognizer.app.view.contract.HistoryContract;

import java.util.ArrayList;
import java.util.List;

/**
 * History Fragment.
 * Displays scan history and allows notes editing and item deletion (SQLite CRUD).
 * Demonstrates: ListView, SQLite CRUD, custom adapter, event handling.
 */
public class HistoryFragment extends Fragment implements HistoryContract.View {

    private HistoryPresenter presenter;
    private HistoryAdapter adapter;
    private ListView lvHistory;
    private LinearLayout emptyState;

    public HistoryFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        // Initialize views
        lvHistory = view.findViewById(R.id.lvHistory);
        emptyState = view.findViewById(R.id.emptyState);
        EditText etSearch = view.findViewById(R.id.etSearch);

        // Setup adapter
        adapter = new HistoryAdapter(getContext(), new ArrayList<>());
        lvHistory.setAdapter(adapter);

        AppPreferences prefs = AppPreferences.getInstance(getContext());
        presenter = new HistoryPresenter(this, prefs);

        // Set adapter action listeners
        adapter.setOnHistoryActionListener(new HistoryAdapter.OnHistoryActionListener() {
            @Override
            public void onEditNotes(ScanHistory history) {
                showEditNotesDialog(history);
            }

            @Override
            public void onDelete(ScanHistory history) {
                showDeleteConfirmDialog(history);
            }
        });

        // Search text watcher
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                presenter.searchHistory(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Load data
        presenter.loadHistory();

        return view;
    }

    private void showEditNotesDialog(ScanHistory history) {
        if (getContext() == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(getString(R.string.edit_notes));

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_edit_notes, null);
        EditText etNotes = dialogView.findViewById(R.id.etNotes);
        etNotes.setText(history.getNotes());

        builder.setView(dialogView);
        builder.setPositiveButton(getString(R.string.save), (dialog, which) -> {
            String newNotes = etNotes.getText().toString().trim();
            presenter.updateNotes(history.getId(), newNotes);
        });
        builder.setNegativeButton(getString(R.string.cancel), null);
        builder.show();
    }

    private void showDeleteConfirmDialog(ScanHistory history) {
        if (getContext() == null) return;

        new AlertDialog.Builder(getContext())
                .setTitle(getString(R.string.delete_history))
                .setMessage(getString(R.string.confirm_delete))
                .setPositiveButton(getString(R.string.yes), (dialog, which) -> presenter.deleteHistory(history.getId()))
                .setNegativeButton(getString(R.string.no), null)
                .show();
    }

    // =================== HistoryContract.View Implementation ===================

    @Override
    public void showHistory(List<ScanHistory> historyList) {
        emptyState.setVisibility(View.GONE);
        lvHistory.setVisibility(View.VISIBLE);
        adapter.updateData(historyList);
    }

    @Override
    public void showEmptyState() {
        emptyState.setVisibility(View.VISIBLE);
        lvHistory.setVisibility(View.GONE);
    }

    @Override
    public void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showMessage(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void refreshList() {
        presenter.loadHistory();
    }
}
