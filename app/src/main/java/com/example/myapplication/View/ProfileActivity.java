package com.example.myapplication.View;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.example.myapplication.R;
import com.example.myapplication.Controller.UserController;
import com.example.myapplication.Model.User;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
public class ProfileActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private TextView textViewName, textViewAboutMe, textViewInterests, textViewLinkedIn, textViewGitHub;
    private BottomNavigationView bottomNavigationView;
    private UserController userController;
    private FirebaseAuth mAuth;
    private ImageView imageViewProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize views
        Toolbar toolbar = findViewById(R.id.toolbar);
        textViewName = findViewById(R.id.textViewName);
        textViewAboutMe = findViewById(R.id.textViewAboutMe);
        textViewInterests = findViewById(R.id.textViewInterests);
        textViewLinkedIn = findViewById(R.id.textViewLinkedIn);
        textViewGitHub = findViewById(R.id.textViewGitHub);
        imageViewProfile = findViewById(R.id.imageViewProfile);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        userController = new UserController();
        mAuth = FirebaseAuth.getInstance();

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        // Toolbar setup
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Profile");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));

        // Setup Bottom Navigation
        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);

        // Setup profile image click
        imageViewProfile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 1);
        });

        if (FirebaseAuth.getInstance().getCurrentUser().isAnonymous()) {
            Toast.makeText(this, "Guests cannot view profiles", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Load profile data
        loadProfile();
    }

    private void loadProfile() {
        userController.getUserProfile(new UserController.UserCallback() {
            @Override
            public void onSuccess(User user) {
                textViewName.setText(user.getName() != null ? user.getName() : "Unknown Name");
                textViewAboutMe.setText(user.getAboutMe() != null ? user.getAboutMe() : "");
                textViewInterests.setText(user.getInterests() != null ? user.getInterests() : "No interests set");
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(ProfileActivity.this, "Failed to load profile: " + error, Toast.LENGTH_SHORT).show();
            }
        });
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            Uri selectedImage = data.getData();
            imageViewProfile.setImageURI(selectedImage);
            // TODO: Implement profile image upload to Firebase
        }
    }
}