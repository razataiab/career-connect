package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.Controller.AuthController;
import com.example.myapplication.R;
import com.example.myapplication.Controller.UserController;
import com.example.myapplication.Model.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText editTextFullName, editTextEmail, editTextPassword, editTextConfirmPassword;
    private MaterialButton buttonSignUp, buttonGoogleSignUp, buttonGuestSignUp;
    private TextView textViewLogin;
    private ImageView imageViewBack;
    private AuthController authController;
    private UserController userController;
    private FirebaseAuth mAuth;
    private static final int RC_SIGN_IN = 9001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Set status bar color to white
        getWindow().setStatusBarColor(getResources().getColor(android.R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        // Initialize UI components
        editTextFullName = findViewById(R.id.editTextFullName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        buttonSignUp = findViewById(R.id.buttonSignUp);
        buttonGoogleSignUp = findViewById(R.id.buttonGoogleSignUp);
        buttonGuestSignUp = findViewById(R.id.buttonGuestSignUp);
        textViewLogin = findViewById(R.id.textViewLogin);
        imageViewBack = findViewById(R.id.imageViewBack);

        // Initialize controllers
        authController = new AuthController();
        userController = new UserController();
        mAuth = FirebaseAuth.getInstance();

        // Set click listeners
        buttonSignUp.setOnClickListener(v -> registerUser());
        buttonGoogleSignUp.setOnClickListener(v -> signInWithGoogle());
//        buttonGuestSignUp.setOnClickListener(v -> signInAsGuest());
        textViewLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
        });
        imageViewBack.setOnClickListener(v -> onBackPressed());

        // Setup text change listeners
        setupTextChangeListener(editTextFullName);
        setupTextChangeListener(editTextEmail);
        setupTextChangeListener(editTextPassword);
        setupTextChangeListener(editTextConfirmPassword);
    }

    private void setupTextChangeListener(TextInputEditText editText) {
        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                // Change hint color to pink when focused
                editText.setHintTextColor(getResources().getColor(R.color.pinkish));
            } else {
                // Reset hint color to gray when not focused
                editText.setHintTextColor(getResources().getColor(R.color.gray));
            }
        });
    }

    private void registerUser() {
        String fullName = editTextFullName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String confirmPassword = editTextConfirmPassword.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        authController.register(email, password, new AuthController.AuthCallback() {
            @Override
            public void onSuccess() {
                String uid = mAuth.getCurrentUser().getUid();
                User user = new User(uid, fullName, "", "");
                userController.saveUserProfile(user, new UserController.SaveUserCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(RegisterActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(RegisterActivity.this, "Failed to save profile: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(RegisterActivity.this, "Registration failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void signInWithGoogle() {
        // Implement Google Sign-In functionality
        Toast.makeText(this, "Google Sign-In feature coming soon", Toast.LENGTH_SHORT).show();

        // When implementing, use the code that was commented out in the original file
        // Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        // startActivityForResult(signInIntent, RC_SIGN_IN);
    }

//    private void signInAsGuest() {
//        // Implement guest sign-in logic
//        Toast.makeText(this, "Signing in as guest...", Toast.LENGTH_SHORT).show();
//
//        // Example implementation - modify as needed for your app
//        authController.signInAnonymously(new AuthController.AuthCallback() {
//            @Override
//            public void onSuccess() {
//                String uid = mAuth.getCurrentUser().getUid();
//                User user = new User(uid, "Guest User", "", "");
//                userController.saveUserProfile(user, new UserController.SaveUserCallback() {
//                    @Override
//                    public void onSuccess() {
//                        Intent intent = new Intent(RegisterActivity.this, UserDashboardActivity.class);
//                        startActivity(intent);
//                        finish();
//                    }
//
//                    @Override
//                    public void onFailure(String error) {
//                        Toast.makeText(RegisterActivity.this, "Failed to create guest profile: " + error, Toast.LENGTH_SHORT).show();
//                    }
//                });
//            }
//
//            @Override
//            public void onFailure(String error) {
//                Toast.makeText(RegisterActivity.this, "Guest sign-in failed: " + error, Toast.LENGTH_SHORT).show();
//            }
//        });
//    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // This method can be uncommented and completed when Google Sign-In is implemented
        /*
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account);
            } catch (ApiException e) {
                Toast.makeText(this, "Google sign-in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
        */
    }

    // Method for handling Google authentication - can be uncommented when needed
    /*
    private void firebaseAuthWithGoogle(GoogleSignInAccount acct) {
        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String fullName = acct.getDisplayName();
                        String uid = mAuth.getCurrentUser().getUid();
                        User user = new User(uid, fullName, "", "");
                        userController.saveUserProfile(user, new UserController.SaveUserCallback() {
                            @Override
                            public void onSuccess() {
                                Intent intent = new Intent(RegisterActivity.this, UserDashboardActivity.class);
                                startActivity(intent);
                                finish();
                            }

                            @Override
                            public void onFailure(String error) {
                                Toast.makeText(RegisterActivity.this, "Failed to save profile: " + error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(this, "Authentication failed: " +
                            (task.getException() != null ? task.getException().getMessage() : "Unknown error"),
                            Toast.LENGTH_SHORT).show();
                    }
                });
    }
    */
}