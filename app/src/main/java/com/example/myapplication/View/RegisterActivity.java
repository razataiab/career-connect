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

/**
 * Activity for handling user registration.
 * Provides options to register with email/password, Google, or as a guest, and validates input fields.
 */
public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText editTextFullName, editTextEmail, editTextPassword, editTextConfirmPassword;
    private MaterialButton buttonSignUp, buttonGoogleSignUp, buttonGuestSignUp;
    private TextView textViewLogin;
    private ImageView imageViewBack;
    private AuthController authController;
    private UserController userController;
    private FirebaseAuth mAuth;
    private static final int RC_SIGN_IN = 9001;

    /**
     * Called when the activity is first created.
     * Initializes UI components, sets up click listeners, and prepares controllers for registration.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the most recent data supplied in onSaveInstanceState(Bundle).
     *                           Otherwise, it is null.
     */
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

    /**
     * Configures a focus change listener for a text input field to adjust hint color.
     *
     * @param editText The TextInputEditText to monitor for focus changes.
     */
    private void setupTextChangeListener(TextInputEditText editText) {
        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                editText.setHintTextColor(getResources().getColor(R.color.pinkish));
            } else {
                editText.setHintTextColor(getResources().getColor(R.color.gray));
            }
        });
    }

    /**
     * Registers a new user with email and password.
     * Validates input fields and saves user profile data upon successful registration.
     */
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

    /**
     * Initiates Google Sign-In process.
     * Currently displays a placeholder message as the feature is not fully implemented.
     */
    private void signInWithGoogle() {
        Toast.makeText(this, "Google Sign-In feature coming soon", Toast.LENGTH_SHORT).show();
    }
}