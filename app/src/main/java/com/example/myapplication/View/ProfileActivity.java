package com.example.myapplication.View;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.example.myapplication.R;
import com.example.myapplication.Controller.UserController;
import com.example.myapplication.Model.User;

public class ProfileActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {
    private TextView textViewName, textViewEmail;
    private EditText editTextAboutMe, editTextInterests;
    private Button buttonSave, buttonLogout, buttonDeleteAccount;
    private BottomNavigationView bottomNavigationView;
    private UserController userController;
    private FirebaseAuth mAuth;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Profile");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        textViewName = findViewById(R.id.textViewName);
        textViewEmail = findViewById(R.id.textViewEmail);
        editTextAboutMe = findViewById(R.id.editTextAboutMe);
        editTextInterests = findViewById(R.id.editTextInterests);
        buttonSave = findViewById(R.id.buttonSave);
        buttonLogout = findViewById(R.id.buttonLogout);
        buttonDeleteAccount = findViewById(R.id.buttonDeleteAccount);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        userController = new UserController();
        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences("loginPrefs", MODE_PRIVATE);

        bottomNavigationView.setOnNavigationItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);

        loadProfile();

        buttonSave.setOnClickListener(v -> saveProfile());
        buttonLogout.setOnClickListener(v -> logout());
        buttonDeleteAccount.setOnClickListener(v -> deleteAccount());
    }

    private void loadProfile() {
        userController.getUserProfile(new UserController.UserCallback() {
            @Override
            public void onSuccess(User user) {
                textViewName.setText(user.getName() != null ? user.getName() : "Unknown Name");
                textViewEmail.setText(mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getEmail() : "No Email");
                editTextAboutMe.setText(user.getAboutMe() != null ? user.getAboutMe() : "");
                editTextInterests.setText(user.getInterests() != null ? user.getInterests() : "");
            }

            @Override
            public void onFailure(String error) {
                if (error.contains("offline")) {
                    Toast.makeText(ProfileActivity.this, "You are offline. Displaying cached data.", Toast.LENGTH_SHORT).show();
                    textViewEmail.setText(mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getEmail() : "No Email");
                    textViewName.setText("Cached Name (Offline)");
                    editTextAboutMe.setText("Cached About Me (Offline)");
                    editTextInterests.setText("Cached Interests (Offline)");
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to load profile: " + error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void saveProfile() {
        String name = textViewName.getText().toString().trim();
        String aboutMe = editTextAboutMe.getText().toString().trim();
        String interests = editTextInterests.getText().toString().trim();
        User user = new User(name, aboutMe, interests);
        userController.saveUserProfile(user, new UserController.SaveUserCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(ProfileActivity.this, "Profile saved", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(ProfileActivity.this, "Failed to save profile: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logout() {
        mAuth.signOut();
        sharedPreferences.edit().putBoolean("rememberMe", false).apply();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void deleteAccount() {
        mAuth.getCurrentUser().delete()
                .addOnSuccessListener(aVoid -> {
                    sharedPreferences.edit().putBoolean("rememberMe", false).apply();
                    Toast.makeText(ProfileActivity.this, "Account deleted", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(ProfileActivity.this, "Failed to delete account: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.navigation_home) {
            startActivity(new Intent(this, UserDashboardActivity.class));
            return true;
        } else if (itemId == R.id.navigation_search) {
            startActivity(new Intent(this, EventSearchActivity.class));
            return true;
        } else if (itemId == R.id.navigation_create_reminder) {
            startActivity(new Intent(this, CreateReminderActivity.class));
            return true;
        } else if (itemId == R.id.navigation_reminder_list) {
            startActivity(new Intent(this, ReminderListActivity.class));
            return true;
        } else if (itemId == R.id.navigation_profile) {
            return true;
        }
        return false;
    }
}