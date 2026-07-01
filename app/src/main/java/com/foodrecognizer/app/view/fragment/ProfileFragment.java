package com.foodrecognizer.app.view.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.foodrecognizer.app.R;
import com.foodrecognizer.app.helper.AppPreferences;
import com.foodrecognizer.app.presenter.ProfilePresenter;
import com.foodrecognizer.app.view.LoginActivity;
import com.foodrecognizer.app.view.contract.ProfileContract;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class ProfileFragment extends Fragment implements ProfileContract.View {

    private ProfilePresenter presenter;
    private TextView tvProfileName, tvProfileEmail;
    private SwitchMaterial switchDarkMode;

    public ProfileFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);

        View menuFavorites = view.findViewById(R.id.menuFavorites);
        View menuAbout = view.findViewById(R.id.menuAbout);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        AppPreferences prefs = AppPreferences.getInstance(getContext());
        presenter = new ProfilePresenter(this, prefs);

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            presenter.onDarkModeChanged(isChecked);
            if (getActivity() != null) {
                getActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        menuFavorites.setOnClickListener(v -> {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), com.foodrecognizer.app.view.FavoritesActivity.class);
                startActivity(intent);
            }
        });
        menuAbout.setOnClickListener(v -> showAboutDialog());
        btnLogout.setOnClickListener(v -> showLogoutConfirmDialog());

        presenter.loadProfile();

        return view;
    }

    private void showLogoutConfirmDialog() {
        if (getContext() == null) return;

        new AlertDialog.Builder(getContext())
                .setTitle(getString(R.string.btn_logout))
                .setMessage(getString(R.string.confirm_logout))
                .setPositiveButton(getString(R.string.yes), (dialog, which) -> presenter.onLogoutClicked())
                .setNegativeButton(getString(R.string.no), null)
                .show();
    }

    @Override
    public void showUserInfo(String name, String email) {
        tvProfileName.setText(name);
        tvProfileEmail.setText(email);
    }

    @Override
    public void setDarkModeSwitch(boolean enabled) {
        switchDarkMode.setChecked(enabled);
    }

    @Override
    public void setNotificationSwitch(boolean enabled) {
    }

    @Override
    public void navigateToLogin() {
        if (getActivity() == null) return;
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        getActivity().finish();
    }

    @Override
    public void showMessage(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showAboutDialog() {
        if (getContext() == null) return;

        new AlertDialog.Builder(getContext())
                .setTitle(getString(R.string.about))
                .setMessage(getString(R.string.about_text))
                .setPositiveButton(getString(R.string.ok), null)
                .show();
    }
}
