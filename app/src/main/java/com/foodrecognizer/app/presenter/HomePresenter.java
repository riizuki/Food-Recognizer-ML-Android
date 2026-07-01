package com.foodrecognizer.app.presenter;

import android.net.Uri;

import com.foodrecognizer.app.view.contract.HomeContract;

/**
 * Presenter for Home feature (MVP pattern).
 */
public class HomePresenter implements HomeContract.Presenter {

    private final HomeContract.View view;
    private String imagePath;

    public HomePresenter(HomeContract.View view) {
        this.view = view;
    }

    @Override
    public void onCameraClicked() {
        view.launchCamera();
    }

    @Override
    public void onGalleryClicked() {
        view.launchGallery();
    }

    @Override
    public void onAnalyzeClicked() {
        if (imagePath == null || imagePath.isEmpty()) {
            view.showError("Please pick an image first");
            return;
        }
        view.navigateToResult(imagePath);
    }

    @Override
    public void onImageSelected(Uri imageUri) {
        view.showImagePreview(imageUri);
    }

    @Override
    public void setImagePath(String path) {
        this.imagePath = path;
    }

    @Override
    public String getImagePath() {
        return imagePath;
    }
}
