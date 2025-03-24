package com.example.myapplication.Controller;

import com.example.myapplication.Data.FirebaseAuthService;

/**
 * Controller class for handling authentication operations.
 * This class provides methods for signing in, registering, resetting passwords, and signing in anonymously.
 */
public class AuthController {
    private final FirebaseAuthService authService;

    /**
     * Constructs an AuthController instance.
     * Initializes the Firebase authentication service.
     */
    public AuthController() {
        authService = new FirebaseAuthService();
    }

    /**
     * Signs in a user with the provided email and password.
     *
     * @param email The user's email.
     * @param password The user's password.
     * @param callback The callback to handle the result of the operation.
     */
    public void signIn(String email, String password, AuthCallback callback) {
        authService.signIn(email, password, new FirebaseAuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                callback.onSuccess();
            }

            @Override
            public void onFailure(String error) {
                callback.onFailure(error);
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
        authService.register(email, password, new FirebaseAuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                callback.onSuccess();
            }

            @Override
            public void onFailure(String error) {
                callback.onFailure(error);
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
        authService.resetPassword(email, new FirebaseAuthService.ResetPasswordCallback() {
            @Override
            public void onSuccess() {
                callback.onSuccess();
            }

            @Override
            public void onFailure(String error) {
                callback.onFailure(error);
            }
        });
    }

    /**
     * Signs in a user anonymously.
     *
     * @param callback The callback to handle the result of the operation.
     */
    public void signInAnonymously(AuthCallback callback) {
        authService.signInAnonymously(new FirebaseAuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                callback.onSuccess();
            }

            @Override
            public void onFailure(String error) {
                callback.onFailure(error);
            }
        });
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