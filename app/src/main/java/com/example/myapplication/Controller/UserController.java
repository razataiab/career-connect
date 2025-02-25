package com.example.myapplication.Controller;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.myapplication.Model.User;

public class UserController {
    private final FirebaseFirestore db;
    private final String userId;

    public UserController() {
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    public void getUserProfile(UserCallback callback) {
        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        User user = document.toObject(User.class);
                        callback.onSuccess(user);
                    } else {
                        // Default profile if none exists
                        User defaultUser = new User("User Name", "", "");
                        saveUserProfile(defaultUser, new SaveUserCallback() {
                            @Override
                            public void onSuccess() {
                                callback.onSuccess(defaultUser);
                            }

                            @Override
                            public void onFailure(String error) {
                                callback.onFailure(error);
                            }
                        });
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void saveUserProfile(User user, SaveUserCallback callback) {
        db.collection("users").document(userId)
                .set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public interface UserCallback {
        void onSuccess(User user);
        void onFailure(String error);
    }

    public interface SaveUserCallback {
        void onSuccess();
        void onFailure(String error);
    }
}