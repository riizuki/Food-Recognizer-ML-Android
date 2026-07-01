package com.foodrecognizer.app.view.fragment;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.foodrecognizer.app.R;
import com.foodrecognizer.app.presenter.HomePresenter;
import com.foodrecognizer.app.view.ResultActivity;
import com.foodrecognizer.app.view.contract.HomeContract;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment implements HomeContract.View {

    private static final int CAMERA_PERMISSION_CODE = 2001;
    private static final int CAMERA_REQUEST_CODE = 2002;
    private static final int GALLERY_REQUEST_CODE = 2003;

    private HomePresenter presenter;
    private ImageView ivPreview;
    private LinearLayout placeholderContainer;
    private Uri cameraImageUri;

    public HomeFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        presenter = new HomePresenter(this);

        ivPreview = view.findViewById(R.id.ivPreview);
        placeholderContainer = view.findViewById(R.id.placeholderContainer);
        MaterialCardView cardImagePreview = view.findViewById(R.id.cardImagePreview);
        MaterialCardView cardCamera = view.findViewById(R.id.cardCamera);
        MaterialCardView cardGallery = view.findViewById(R.id.cardGallery);
        MaterialButton btnAnalyze = view.findViewById(R.id.btnAnalyze);

        cardImagePreview.setOnClickListener(v -> presenter.onCameraClicked());
        cardCamera.setOnClickListener(v -> presenter.onCameraClicked());
        cardGallery.setOnClickListener(v -> presenter.onGalleryClicked());
        btnAnalyze.setOnClickListener(v -> presenter.onAnalyzeClicked());

        return view;
    }

    @Override
    public void launchCamera() {
        if (getContext() == null || getActivity() == null) return;

        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            openCamera();
        }
    }

    @Override
    public void launchGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, GALLERY_REQUEST_CODE);
    }

    private void openCamera() {
        if (getContext() == null || getActivity() == null) return;

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getContext().getPackageManager()) != null) {
            try {
                File photoFile = createImageFile();
                cameraImageUri = FileProvider.getUriForFile(getContext(),
                        getContext().getPackageName() + ".fileprovider", photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
                startActivityForResult(takePictureIntent, CAMERA_REQUEST_CODE);
            } catch (IOException ex) {
                showError("Gagal membuat berkas gambar: " + ex.getMessage());
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                showError("Izin kamera diperlukan untuk mengambil foto");
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == CAMERA_REQUEST_CODE) {
                if (cameraImageUri != null) {
                    startCrop(cameraImageUri);
                }
            } else if (requestCode == GALLERY_REQUEST_CODE && data != null) {
                Uri selectedImageUri = data.getData();
                if (selectedImageUri != null) {
                    startCrop(selectedImageUri);
                }
            } else if (requestCode == UCrop.REQUEST_CROP && data != null) {
                Uri resultUri = UCrop.getOutput(data);
                if (resultUri != null) {
                    presenter.onImageSelected(resultUri);
                }
            }
        } else if (resultCode == UCrop.RESULT_ERROR && data != null) {
            final Throwable cropError = UCrop.getError(data);
            if (cropError != null) {
                showError("Gagal memotong gambar: " + cropError.getMessage());
            }
        }
    }

    private void startCrop(@NonNull Uri uri) {
        if (getContext() == null || getActivity() == null) return;

        String destinationFileName = "cropped_image_" + System.currentTimeMillis() + ".jpg";
        File cacheDir = getContext().getCacheDir();
        File destinationFile = new File(cacheDir, destinationFileName);

        UCrop.Options options = new UCrop.Options();
        options.setToolbarColor(ContextCompat.getColor(getContext(), R.color.primary));
        options.setStatusBarColor(ContextCompat.getColor(getContext(), R.color.primary_dark));
        options.setToolbarWidgetColor(ContextCompat.getColor(getContext(), R.color.white));

        UCrop.of(uri, Uri.fromFile(destinationFile))
                .withOptions(options)
                .start(getContext(), this);
    }

    @Override
    public void showImagePreview(Uri imageUri) {
        placeholderContainer.setVisibility(View.GONE);
        ivPreview.setVisibility(View.VISIBLE);
        ivPreview.setImageURI(imageUri);
        presenter.setImagePath(imageUri.getPath());
    }

    @Override
    public void showPlaceholder() {
        placeholderContainer.setVisibility(View.VISIBLE);
        ivPreview.setVisibility(View.GONE);
        presenter.setImagePath(null);
    }

    @Override
    public void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void navigateToResult(String imagePath) {
        if (getActivity() == null) return;
        Intent intent = new Intent(getActivity(), ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_IMAGE_PATH, imagePath);
        startActivity(intent);
    }
}
