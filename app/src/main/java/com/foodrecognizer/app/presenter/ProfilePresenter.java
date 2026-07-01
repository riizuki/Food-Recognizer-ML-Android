package com.foodrecognizer.app.presenter;

import com.foodrecognizer.app.helper.AppPreferences;
import com.foodrecognizer.app.view.contract.ProfileContract;

/**
 * Presenter for Profile feature (MVP pattern).
 * Manages user settings via SharedPreferences.
 */
public class ProfilePresenter implements ProfileContract.Presenter {

    private final ProfileContract.View view;
    private final AppPreferences prefs;

    public ProfilePresenter(ProfileContract.View view, AppPreferences prefs) {
        this.view = view;
        this.prefs = prefs;
    }

    @Override
    public void loadProfile() {
        String name = prefs.getUserName();
        String email = prefs.getUserEmail();
        view.showUserInfo(name, email);
        view.setDarkModeSwitch(prefs.isDarkMode());
        view.setNotificationSwitch(prefs.isNotificationEnabled());
    }

    @Override
    public void onDarkModeChanged(boolean enabled) {
        prefs.setDarkMode(enabled);
    }

    @Override
    public void onNotificationChanged(boolean enabled) {
        prefs.setNotificationEnabled(enabled);
    }

    @Override
    public void onLogoutClicked() {
        com.foodrecognizer.app.helper.FirebaseHelper.getInstance().getAuth().signOut();
        prefs.clearLoginSession();
        view.navigateToLogin();
    }
}
