package com.example.myapplication.Controller;

import com.example.myapplication.Data.FirebaseAuthService;

public class AuthController {
    private final FirebaseAuthService authService;

    public AuthController() {
        authService = new FirebaseAuthService();
    }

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

    public interface AuthCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public interface ResetPasswordCallback {
        void onSuccess();
        void onFailure(String error);
    }
}