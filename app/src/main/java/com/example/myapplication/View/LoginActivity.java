package com.example.myapplication.View;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;
import com.example.myapplication.Controller.AuthController;
import com.example.myapplication.Data.FirebaseAuthService;
import com.example.myapplication.R;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import java.io.IOException;
import java.util.concurrent.Executors;

/**
 * Activity for user login and authentication.
 *
 * This activity provides interfaces for:
 * - Email/password login
 * - Google Sign-In
 * - Guest sign-in
 * - Password reset
 * - New user registration
 *
 * It handles authentication logic and navigation to the main dashboard upon successful login.
 */
public class LoginActivity extends AppCompatActivity {
    private EditText editTextEmail, editTextPassword;
    private Button buttonLogin, buttonGoogleSignIn, buttonGuestSignIn;
    private TextView textViewForgetPassword, textViewRegister;
    private SwitchCompat switchRememberMe;
    private FirebaseAuthService authService;
    private FirebaseAuth mAuth;
    private SharedPreferences sharedPreferences;
    private AuthController authController;
    private CredentialManager credentialManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Set status bar color to white
        getWindow().setStatusBarColor(getResources().getColor(android.R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        initializeViews();
        setupAuthComponents();
        setupClickListeners();
        checkRememberMeStatus();
    }

    private void initializeViews() {
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonGoogleSignIn = findViewById(R.id.buttonGoogleSignIn);
        buttonGuestSignIn = findViewById(R.id.buttonGuestSignIn);
        textViewForgetPassword = findViewById(R.id.textViewForgetPassword);
        textViewRegister = findViewById(R.id.textViewRegisterNow);
        switchRememberMe = findViewById(R.id.switchRememberMe);

        credentialManager = CredentialManager.create(this);
    }

    private void setupAuthComponents() {
        authService = new FirebaseAuthService();
        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences("loginPrefs", MODE_PRIVATE);
        authController = new AuthController();
    }

    private void setupClickListeners() {
        buttonLogin.setOnClickListener(v -> loginUser());
        buttonGoogleSignIn.setOnClickListener(v -> initiateGoogleSignIn());
        buttonGuestSignIn.setOnClickListener(v -> signInAsGuest());

        textViewForgetPassword.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ResetPasswordActivity.class)));

        textViewRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        setupTextChangeListeners();
    }

    private void initiateGoogleSignIn() {
        GetGoogleIdOption googleIdOption = new GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true) // Show authorized accounts first
                .setServerClientId(getString(R.string.default_web_client_id))
                .setAutoSelectEnabled(false) // Disable auto-select to force account picker
                .setNonce("your_random_nonce") // Add security nonce
                .build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build();

        credentialManager.getCredentialAsync(
                this,
                request,
                new CancellationSignal(),
                Executors.newSingleThreadExecutor(),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        handleCredential(result.getCredential());
                    }

                    @Override
                    public void onError(GetCredentialException e) {
                        runOnUiThread(() -> {
                            Log.e("GoogleSignIn", "Error code: " + e);
                            Toast.makeText(LoginActivity.this,
                                    "Sign-in error: " + "No Google Accounts available",
                                    Toast.LENGTH_LONG).show();
                        });
                    }
                }
        );
    }

    private void handleCredential(Credential credential) {
        if (credential instanceof CustomCredential) {
            CustomCredential customCredential = (CustomCredential) credential;
            if (GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(customCredential.getType())) {
                GoogleIdTokenCredential googleCredential = GoogleIdTokenCredential
                        .createFrom(customCredential.getData());
                authenticateWithFirebase(googleCredential.getIdToken());
                return;
            }
        }
        showToast("Unsupported credential type");
    }

    private void authenticateWithFirebase(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        handleSuccessfulSignIn();
                    } else {
                        handleSignInFailure(task.getException());
                    }
                });
    }

    private void handleSuccessfulSignIn() {
        if (switchRememberMe.isChecked()) {
            sharedPreferences.edit().putBoolean("rememberMe", true).apply();
        }
        navigateToDashboard();
    }

    private void handleGoogleSignInError(GetCredentialException e) {
        Log.e("GoogleSignIn", "Sign-in error: " + "No Google Accounts available");
        showToast("Google sign-in failed: " + "No Google Accounts available");
    }

    private void handleSignInFailure(Exception exception) {
        Log.e("AuthFailure", "Sign-in error", exception);
        showToast("Authentication failed: " + exception.getLocalizedMessage());
    }

    // Existing methods remain unchanged below this point
    private void setupTextChangeListeners() {
        editTextEmail.setOnFocusChangeListener((v, hasFocus) -> updateHintColor(editTextEmail, hasFocus));
        editTextPassword.setOnFocusChangeListener((v, hasFocus) -> updateHintColor(editTextPassword, hasFocus));
    }

    private void updateHintColor(EditText editText, boolean hasFocus) {
        editText.setHintTextColor(getResources().getColor(hasFocus ? R.color.gray : R.color.gray));
    }

    private void loginUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        authService.signIn(email, password, new FirebaseAuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                handleRememberMe(email, password);
                navigateToDashboard();
            }

            @Override
            public void onFailure(String error) {
                showToast("Login failed: " + error);
            }
        });
    }

    private void handleRememberMe(String email, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (switchRememberMe.isChecked()) {
            editor.putBoolean("rememberMe", true)
                    .putString("savedEmail", email)
                    .putString("savedPassword", password);
        } else {
            editor.clear();
        }
        editor.apply();
    }

    private void checkRememberMeStatus() {
        if (sharedPreferences.getBoolean("rememberMe", false) && mAuth.getCurrentUser() != null) {
            navigateToDashboard();
        }
    }

    private void signInAsGuest() {
        authController.signInAnonymously(new AuthController.AuthCallback() {
            @Override
            public void onSuccess() {
                navigateToDashboard();
            }

            @Override
            public void onFailure(String error) {
                showToast("Guest login failed: " + error);
            }
        });
    }

    private void navigateToDashboard() {
        startActivity(new Intent(this, UserDashboardActivity.class));
        finish();
    }

    private void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show());
    }
}