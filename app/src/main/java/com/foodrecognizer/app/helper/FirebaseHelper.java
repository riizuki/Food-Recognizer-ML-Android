package com.foodrecognizer.app.helper;

import com.foodrecognizer.app.model.FavoriteMeal;
import com.foodrecognizer.app.model.ScanHistory;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FirebaseHelper {

    private static FirebaseHelper instance;
    private final FirebaseAuth auth;
    private final FirebaseDatabase database;

    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    private FirebaseHelper() {
        this.auth = FirebaseAuth.getInstance();
        
        // Menggunakan URL database default proyek Firebase Anda.
        // Jika database Anda berada di Singapura, URL regional ini akan digunakan.
        String dbUrl = "https://food-recognition-e29a3-default-rtdb.asia-southeast1.firebasedatabase.app";
        this.database = FirebaseDatabase.getInstance(dbUrl);
        
        try {
            // Mengaktifkan penyimpanan lokal (offline capability)
            this.database.setPersistenceEnabled(true);
        } catch (Exception e) {
            // Pengaturan persistensi harus dilakukan sebelum referensi database dibuat.
        }
    }

    public FirebaseAuth getAuth() {
        return auth;
    }

    public String getCurrentUserUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : "demo_user_id";
    }

    public String getCurrentUserEmail() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getEmail() : "admin@gmail.com";
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    private DatabaseReference getUserNode() {
        String uid = getCurrentUserUid();
        if (uid.isEmpty()) {
            throw new IllegalStateException("Pengguna belum masuk");
        }
        return database.getReference("users").child(uid);
    }

    private String sanitizeKey(String key) {
        if (key == null) return "unknown";
        return key.replaceAll("[.\\$#\\[\\]/]", "_");
    }

    public Task<Void> saveUserName(String uid, String name) {
        return database.getReference("users").child(uid).child("name").setValue(name);
    }

    public void getUserName(String uid, ValueEventListener listener) {
        database.getReference("users").child(uid).child("name").addListenerForSingleValueEvent(listener);
    }

    public Task<Void> saveHistory(ScanHistory history) {
        DatabaseReference historyRef = getUserNode().child("history").push();
        String pushId = historyRef.getKey();
        history.setId(pushId);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        history.setCreatedAt(sdf.format(new Date()));

        return historyRef.setValue(history);
    }

    public void getHistoryList(ValueEventListener listener) {
        getUserNode().child("history").orderByChild("createdAt").addValueEventListener(listener);
    }

    public Task<Void> updateHistoryNotes(String historyId, String notes) {
        return getUserNode().child("history").child(historyId).child("notes").setValue(notes);
    }

    public Task<Void> deleteHistoryItem(String historyId) {
        return getUserNode().child("history").child(historyId).removeValue();
    }

    public Task<Void> clearAllHistory() {
        return getUserNode().child("history").removeValue();
    }

    public Task<Void> addFavorite(String foodName, String imageUrl, String recipe) {
        String cleanKey = sanitizeKey(foodName);
        FavoriteMeal meal = new FavoriteMeal(cleanKey, foodName, imageUrl, "", recipe);
        return getUserNode().child("favorites").child(cleanKey).setValue(meal);
    }

    public void isFavorite(String foodName, ValueEventListener listener) {
        String cleanKey = sanitizeKey(foodName);
        getUserNode().child("favorites").child(cleanKey).addListenerForSingleValueEvent(listener);
    }

    public Task<Void> removeFavorite(String foodName) {
        String cleanKey = sanitizeKey(foodName);
        return getUserNode().child("favorites").child(cleanKey).removeValue();
    }

    public void getFavoritesList(ValueEventListener listener) {
        getUserNode().child("favorites").orderByChild("addedAtTime").addValueEventListener(listener);
    }
}
