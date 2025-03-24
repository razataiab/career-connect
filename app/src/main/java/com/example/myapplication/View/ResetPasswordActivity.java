package com.example.myapplication.View;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;
import com.example.myapplication.Controller.AuthController;

/**
 * Activity for resetting a user's password.
 * Allows users to request a password reset email by providing their registered email address.
 */
public class ResetPasswordActivity extends AppCompatActivity {
    private EditText editTextEmail;
    private ImageView imageViewBack;
    private Button buttonSendResetLink;
    private AuthController authController;

    /**
     * Called when the activity is first created.
     * Initializes UI components and sets up click listeners for sending reset emails.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the most recent data supplied in onSaveInstanceState(Bundle).
     *                           Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        // Set status bar color to white
        getWindow().setStatusBarColor(getResources().getColor(android.R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        editTextEmail = findViewById(R.id.editTextEmail);
        imageViewBack = findViewById(R.id.imageViewBack);
        buttonSendResetLink = findViewById(R.id.buttonSendResetLink);
        authController = new AuthController();

        buttonSendResetLink.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();
            authController.resetPassword(email, new AuthController.ResetPasswordCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(ResetPasswordActivity.this, "Reset password email sent", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onFailure(String error) {
                    Toast.makeText(ResetPasswordActivity.this, "Failed to send reset email: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        imageViewBack.setOnClickListener(v -> finish());

        // Setup text change listener
        editTextEmail.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                editTextEmail.setHintTextColor(getResources().getColor(R.color.pinkish));
            } else {
                editTextEmail.setHintTextColor(getResources().getColor(R.color.gray));
            }
        });
    }
}