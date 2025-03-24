package com.example.myapplication.View;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.example.myapplication.R;
import com.example.myapplication.Controller.UserController;
import com.example.myapplication.Model.User;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Activity for displaying and managing the user's profile.
 * Allows users to view and edit their profile information, upload a profile image, and perform account actions like logout or deletion.
 */
public class ProfileActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private TextView textViewName, textViewAboutMe, textViewInterests;
    private BottomNavigationView bottomNavigationView;
    private UserController userController;
    private FirebaseAuth mAuth;
    private ImageView imageViewProfile;
    private TextInputLayout aboutMeTextInput, interestsTextInput, linkedInTextInput, additionalSocialTextInput;
    private TextInputEditText editTextAboutMe, editTextInterests, editTextLinkedIn, editTextAdditionalSocial;
    private View buttonAddSocial;

    /**
     * Called when the activity is first created.
     * Initializes UI components, configures the toolbar and bottom navigation, and loads the user's profile data.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the most recent data supplied in onSaveInstanceState(Bundle).
     *                           Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize views
        Toolbar toolbar = findViewById(R.id.toolbar);
        textViewName = findViewById(R.id.textViewName);
        imageViewProfile = findViewById(R.id.imageViewProfile);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        aboutMeTextInput = findViewById(R.id.aboutMeTextInput);
        textViewAboutMe = findViewById(R.id.textViewAboutMe);
        textViewInterests = findViewById(R.id.textViewInterests);
        interestsTextInput = findViewById(R.id.interestsTextInput);
        linkedInTextInput = findViewById(R.id.linkedInTextInput);
        additionalSocialTextInput = findViewById(R.id.textInputAdditionalSocial);
        buttonAddSocial = findViewById(R.id.buttonAddSocial);
        editTextAboutMe = findViewById(R.id.editTextAboutMe);
        editTextInterests = findViewById(R.id.editTextInterests);
        editTextLinkedIn = findViewById(R.id.editTextLinkedIn);
        editTextAdditionalSocial = findViewById(R.id.editTextAdditionalSocial);

        userController = new UserController();
        mAuth = FirebaseAuth.getInstance();

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        toolbar.setPopupTheme(R.style.ThemeOverlay_AppCompat_Light);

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

        // Setup edit buttons
        findViewById(R.id.imageViewEditAboutMe).setOnClickListener(v -> toggleEdit(aboutMeTextInput, editTextAboutMe));
        findViewById(R.id.imageViewEditInterests).setOnClickListener(v -> toggleEdit(interestsTextInput, editTextInterests));
        buttonAddSocial.setOnClickListener(v -> {
            if (additionalSocialTextInput.getVisibility() == View.GONE) {
                additionalSocialTextInput.setVisibility(View.VISIBLE);
            } else {
                additionalSocialTextInput.setVisibility(View.GONE);
            }
        });

        if (FirebaseAuth.getInstance().getCurrentUser().isAnonymous()) {
            Toast.makeText(this, "Guests cannot view profiles", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Load profile data
        loadProfile();
    }

    /**
     * Toggles the visibility of an editable text input field.
     * Shows or hides the input field and requests focus when shown.
     *
     * @param textInputLayout The TextInputLayout to toggle.
     * @param editText        The TextInputEditText within the layout to manage focus and content.
     */
    private void toggleEdit(TextInputLayout textInputLayout, TextInputEditText editText) {
        if (textInputLayout.getVisibility() == View.GONE) {
            textInputLayout.setVisibility(View.VISIBLE);
            editText.requestFocus();
        } else {
            textInputLayout.setVisibility(View.GONE);
            // Save the edited text here if needed
        }
    }

    /**
     * Loads the user's profile data from the UserController and updates the UI.
     */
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

    /**
     * Inflates the options menu for the activity.
     *
     * @param menu The menu to inflate.
     * @return true to display the menu.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.profile_menu, menu);
        return true;
    }

    /**
     * Handles selection of options menu items.
     * Manages logout, account deletion, and back navigation.
     *
     * @param item The menu item that was selected.
     * @return true if the event was handled, false to allow further processing.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_logout) {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        } else if (itemId == R.id.action_delete_account) {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Account")
                    .setMessage("Are you sure you want to delete your account?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            user.delete()
                                    .addOnCompleteListener(task -> {
                                        if (task.isSuccessful()) {
                                            Toast.makeText(ProfileActivity.this, "Account deleted", Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
                                            finish();
                                        } else {
                                            Toast.makeText(ProfileActivity.this, "Failed to delete account: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
            return true;
        } else if (itemId == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Handles navigation item selection from the bottom navigation view.
     *
     * @param item The selected menu item.
     * @return true if the selection was handled, false otherwise.
     */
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

    /**
     * Handles the result of an activity launched for result, such as image selection.
     *
     * @param requestCode The integer request code originally supplied to startActivityForResult().
     * @param resultCode  The integer result code returned by the child activity.
     * @param data        An Intent containing result data.
     */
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