package com.example.myapplication.Data;

import com.google.firebase.auth.FirebaseAuth;

/**
 * Service class for Firebase authentication operations.
 * Provides methods for signing in, registering, resetting passwords, and signing in anonymously.
 */
public class FirebaseAuthService {
    private final FirebaseAuth mAuth;

    /**
     * Constructs a FirebaseAuthService instance.
     * Initializes the Firebase authentication instance.
     */
    public FirebaseAuthService() {
        mAuth = FirebaseAuth.getInstance();
    }

    /**
     * Signs in a user with the provided email and password.
     *
     * @param email The user's email.
     * @param password The user's password.
     * @param callback The callback to handle the result of the operation.
     */
    public void signIn(String email, String password, AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException().getMessage());
                    }
                });
    }

    /**
     * Registers a new user with the provided email and password.
     *
     * @param email The user's email.
     * @param password The user's password.
     * @param callback The callback to handle the result of the operation.
     */
    public void register(String email, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException().getMessage());
                    }
                });
    }

    /**
     * Sends a password reset email to the specified email address.
     *
     * @param email The email address to send the reset email to.
     * @param callback The callback to handle the result of the operation.
     */
    public void resetPassword(String email, ResetPasswordCallback callback) {
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException().getMessage());
                    }
                });
    }

    /**
     * Signs in a user anonymously.
     *
     * @param callback The callback to handle the result of the operation.
     */
    public void signInAnonymously(AuthCallback callback) {
        FirebaseAuth.getInstance().signInAnonymously()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException() != null ? task.getException().getMessage() : "Unknown error");
                    }
                });
    }

    /**
     * Checks if the current user is a guest (anonymous).
     *
     * @return true if the current user is anonymous, false otherwise.
     */
    public boolean isGuestUser() {
        return mAuth.getCurrentUser() != null && mAuth.getCurrentUser().isAnonymous();
    }

    /**
     * Callback interface for authentication operations.
     */
    public interface AuthCallback {
        /**
         * Called when the operation is successful.
         */
        void onSuccess();

        /**
         * Called when the operation fails.
         *
         * @param error The error message.
         */
        void onFailure(String error);
    }

    /**
     * Callback interface for password reset operations.
     */
    public interface ResetPasswordCallback {
        /**
         * Called when the operation is successful.
         */
        void onSuccess();

        /**
         * Called when the operation fails.
         *
         * @param error The error message.
         */
        void onFailure(String error);
    }
}