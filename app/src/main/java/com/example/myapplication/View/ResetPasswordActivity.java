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
import com.google.android.material.imageview.ShapeableImageView;

public class ResetPasswordActivity extends AppCompatActivity {
    private EditText editTextEmail;
    private ImageView imageViewBack;
    private Button buttonSendResetLink;
    private AuthController authController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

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
    }
}