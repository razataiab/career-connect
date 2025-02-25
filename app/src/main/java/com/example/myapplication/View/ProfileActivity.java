package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.UserController;
import com.example.myapplication.Model.User;

public class ProfileActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private TextView textViewName;
    private EditText editTextAboutMe, editTextInterests;
    private Button buttonSave;
    private BottomNavigationView bottomNavigationView;
    private UserController userController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        textViewName = findViewById(R.id.textViewName);
        editTextAboutMe = findViewById(R.id.editTextAboutMe);
        editTextInterests = findViewById(R.id.editTextInterests);
        buttonSave = findViewById(R.id.buttonSave);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        userController = new UserController();

        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);

        loadProfile();

        buttonSave.setOnClickListener(v -> {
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
        });
    }

    private void loadProfile() {
        userController.getUserProfile(new UserController.UserCallback() {
            @Override
            public void onSuccess(User user) {
                textViewName.setText(user.getName());
                editTextAboutMe.setText(user.getAboutMe());
                editTextInterests.setText(user.getInterests());
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(ProfileActivity.this, "Failed to load profile: " + error, Toast.LENGTH_SHORT).show();
            }
        });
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