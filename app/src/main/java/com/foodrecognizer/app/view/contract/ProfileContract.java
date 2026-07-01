package com.foodrecognizer.app.view.contract;

/**
 * MVP Contract for Profile feature.
 */
public interface ProfileContract {

    interface View {
        void showUserInfo(String name, String email);
        void setDarkModeSwitch(boolean enabled);
        void setNotificationSwitch(boolean enabled);
        void navigateToLogin();
        void showMessage(String message);
        void showAboutDialog();
    }

    interface Presenter {
        void loadProfile();
        void onDarkModeChanged(boolean enabled);
        void onNotificationChanged(boolean enabled);
        void onLogoutClicked();
    }
}
