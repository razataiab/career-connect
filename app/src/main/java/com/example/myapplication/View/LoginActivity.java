package com.example.myapplication.View;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import com.example.myapplication.Controller.AuthController;
import com.example.myapplication.R;
import com.example.myapplication.Data.FirebaseAuthService;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;

public class LoginActivity extends AppCompatActivity {
    private EditText editTextEmail, editTextPassword;
    private Button buttonLogin, buttonGoogleSignIn, buttonGuestSignIn;
    private TextView textViewForgetPassword, textViewRegister;
    private SwitchCompat switchRememberMe;
    private FirebaseAuthService authService;
    private FirebaseAuth mAuth;
    private SharedPreferences sharedPreferences;
    private GoogleSignInClient mGoogleSignInClient;
    private static final int RC_SIGN_IN = 9001;
    private AuthController authController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Set status bar color to white
        getWindow().setStatusBarColor(getResources().getColor(android.R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonGoogleSignIn = findViewById(R.id.buttonGoogleSignIn);
        buttonGuestSignIn = findViewById(R.id.buttonGuestSignIn);
        textViewForgetPassword = findViewById(R.id.textViewForgetPassword);
        textViewRegister = findViewById(R.id.textViewRegisterNow);
        switchRememberMe = findViewById(R.id.switchRememberMe);
        authService = new FirebaseAuthService();
        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences("loginPrefs", MODE_PRIVATE);

        authController = new AuthController();

        // Configure Google Sign-In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("AIzaSyBwNE6u8opAVhV6v8gbvndpAUClHT9dd74")
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        buttonGoogleSignIn.setOnClickListener(v -> signInWithGoogle());
        buttonGuestSignIn.setOnClickListener(v -> signInAsGuest());

        // Check if "Remember me" is enabled and user is logged in
        boolean rememberMe = sharedPreferences.getBoolean("rememberMe", false);
        if (rememberMe && mAuth.getCurrentUser() != null) {
            startActivity(new Intent(LoginActivity.this, UserDashboardActivity.class));
            finish();
            return;
        }

        buttonLogin.setOnClickListener(v -> loginUser());
        buttonGoogleSignIn.setOnClickListener(v -> signInWithGoogle());
        textViewForgetPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ResetPasswordActivity.class);
            startActivity(intent);
        });
        textViewRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Setup text change listeners for email and password fields
        setupTextChangeListener(editTextEmail);
        setupTextChangeListener(editTextPassword);
    }

    private void setupTextChangeListener(EditText editText) {
        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                // Change hint color to pink when focused
                editText.setHintTextColor(getResources().getColor(R.color.gray));
            } else {
                // Reset hint color to gray when not focused
                editText.setHintTextColor(getResources().getColor(R.color.gray));
            }
        });
    }

    private void loginUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        authService.signIn(email, password, new FirebaseAuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                if (switchRememberMe.isChecked()) {
                    sharedPreferences.edit()
                            .putBoolean("rememberMe", true)
                            .putString("savedEmail", email)
                            .putString("savedPassword", password)
                            .apply();
                } else {
                    sharedPreferences.edit().clear().apply();
                }
                startActivity(new Intent(LoginActivity.this, UserDashboardActivity.class));
                finish();
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(LoginActivity.this, "Login failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account);
            } catch (ApiException e) {
                Toast.makeText(this, "Google sign-in failed", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void firebaseAuthWithGoogle(GoogleSignInAccount acct) {
        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        if (switchRememberMe.isChecked()) {
                            sharedPreferences.edit().putBoolean("rememberMe", true).apply();
                        } else {
                            sharedPreferences.edit().putBoolean("rememberMe", false).apply();
                        }
                        Intent intent = new Intent(LoginActivity.this, UserDashboardActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Authentication failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void signInAsGuest() {
        authController.signInAnonymously(new AuthController.AuthCallback() {
            @Override
            public void onSuccess() {
                Intent intent = new Intent(LoginActivity.this, UserDashboardActivity.class);
                startActivity(intent);
                finish();
            }
            @Override
            public void onFailure(String error) {
                Toast.makeText(LoginActivity.this, "Guest login failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}