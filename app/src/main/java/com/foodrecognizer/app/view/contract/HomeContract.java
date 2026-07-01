package com.foodrecognizer.app.view.contract;

import android.net.Uri;

/**
 * MVP Contract for Home (Food Scanner) feature.
 */
public interface HomeContract {

    interface View {
        void showImagePreview(Uri imageUri);
        void showPlaceholder();
        void showError(String message);
        void navigateToResult(String imagePath);
        void launchCamera();
        void launchGallery();
    }

    interface Presenter {
        void onCameraClicked();
        void onGalleryClicked();
        void onAnalyzeClicked();
        void onImageSelected(Uri imageUri);
        void setImagePath(String path);
        String getImagePath();
    }
}
