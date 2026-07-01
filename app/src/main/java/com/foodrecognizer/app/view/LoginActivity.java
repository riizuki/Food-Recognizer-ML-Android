package com.foodrecognizer.app.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.foodrecognizer.app.R;
import com.foodrecognizer.app.helper.AppPreferences;
import com.foodrecognizer.app.helper.FirebaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

/**
 * Login Activity.
 * Demonstrates: Firebase Authentication sign in, SharedPreferences sessions, event handling.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private TextInputLayout tilEmail, tilPassword;
    private MaterialCheckBox cbRememberMe;
    private FirebaseHelper firebaseHelper;
    private AppPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        firebaseHelper = FirebaseHelper.getInstance();
        prefs = AppPreferences.getInstance(this);

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnGoRegister = findViewById(R.id.btnGoRegister);

        // Pre-fill email if remembered
        String savedEmail = prefs.getUserEmail();
        if (!savedEmail.isEmpty()) {
            etEmail.setText(savedEmail);
            cbRememberMe.setChecked(true);
        }

        // Event Handling - Login button click
        btnLogin.setOnClickListener(v -> performLogin());

        // Event Handling - Register button click (Intent)
        btnGoRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void performLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            return;
        }

        // Coba autentikasi ke Firebase terlebih dahulu
        firebaseHelper.getAuth().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful() && task.getResult().getUser() != null) {
                        String uid = task.getResult().getUser().getUid();
                        // Ambil nama dari database
                        firebaseHelper.getUserName(uid, new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                String name = snapshot.getValue(String.class);
                                if (name == null) name = "User";

                                if (cbRememberMe.isChecked()) {
                                    prefs.saveLoginSession(email, name);
                                } else {
                                    prefs.setLoggedIn(true);
                                    prefs.setUserEmail(email);
                                    prefs.setUserName(name);
                                }

                                Toast.makeText(LoginActivity.this, "Welcome, " + name + "!", Toast.LENGTH_SHORT).show();
                                navigateToMain();
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                prefs.setLoggedIn(true);
                                prefs.setUserEmail(email);
                                prefs.setUserName("User");
                                Toast.makeText(LoginActivity.this, "Welcome!", Toast.LENGTH_SHORT).show();
                                navigateToMain();
                            }
                        });
                    } else {
                        // Jika gagal koneksi/konfigurasi, dan merupakan akun demo, lakukan bypass offline
                        if (email.equalsIgnoreCase("admin@gmail.com") && password.equals("admin123")) {
                            if (cbRememberMe.isChecked()) {
                                prefs.saveLoginSession(email, "Admin Demo");
                            } else {
                                prefs.setLoggedIn(true);
                                prefs.setUserEmail(email);
                                prefs.setUserName("Admin Demo");
                            }
                            Toast.makeText(LoginActivity.this, "Welcome, Admin Demo (Demo Offline Mode)!", Toast.LENGTH_SHORT).show();
                            navigateToMain();
                        } else {
                            String error = task.getException() != null ? task.getException().getMessage() : "Invalid credentials";
                            Toast.makeText(LoginActivity.this, "Login failed: " + error, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
