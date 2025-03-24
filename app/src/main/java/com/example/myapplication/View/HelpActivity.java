package com.example.myapplication.View;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;

import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.example.myapplication.R;

/**
 * Activity for providing help and support to users.
 * Displays FAQs with expandable answers and allows users to submit queries via email.
 */
public class HelpActivity extends AppCompatActivity {
    private ConstraintLayout faq1Layout, faq2Layout, faq3Layout;
    private ImageView imageViewArrow1, imageViewArrow2, imageViewArrow3;
    private TextView textViewAnswer1, textViewAnswer2, textViewAnswer3;
    private EditText editTextQuery;
    private MaterialButton buttonSendQuery;
    private androidx.appcompat.widget.Toolbar toolbar;

    /**
     * Called when the activity is first created.
     * Initializes UI components, sets up the toolbar, and configures click listeners for FAQs and query submission.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the most recent data supplied in onSaveInstanceState(Bundle).
     *                           Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        faq1Layout = findViewById(R.id.faq1Layout);
        faq2Layout = findViewById(R.id.faq2Layout);
        faq3Layout = findViewById(R.id.faq3Layout);
        imageViewArrow1 = findViewById(R.id.imageViewArrow1);
        imageViewArrow2 = findViewById(R.id.imageViewArrow2);
        imageViewArrow3 = findViewById(R.id.imageViewArrow3);
        textViewAnswer1 = findViewById(R.id.textViewAnswer1);
        textViewAnswer2 = findViewById(R.id.textViewAnswer2);
        textViewAnswer3 = findViewById(R.id.textViewAnswer3);
        editTextQuery = findViewById(R.id.editTextQuery);
        buttonSendQuery = findViewById(R.id.buttonSendQuery);

        faq1Layout.setOnClickListener(v -> toggleAnswer(textViewAnswer1, imageViewArrow1));
        faq2Layout.setOnClickListener(v -> toggleAnswer(textViewAnswer2, imageViewArrow2));
        faq3Layout.setOnClickListener(v -> toggleAnswer(textViewAnswer3, imageViewArrow3));

        buttonSendQuery.setOnClickListener(v -> {
            String query = editTextQuery.getText().toString().trim();
            if (!query.isEmpty()) {
                sendQueryEmail(query);
            } else {
                Toast.makeText(this, "Please enter your query", Toast.LENGTH_SHORT).show();
            }
        });

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        toolbar = findViewById(R.id.toolbar);
        setupToolbar();
    }

    /**
     * Toggles the visibility of an FAQ answer and rotates its associated arrow icon.
     *
     * @param answer The TextView containing the FAQ answer.
     * @param arrow  The ImageView indicating the expansion state.
     */
    private void toggleAnswer(TextView answer, ImageView arrow) {
        if (answer.getVisibility() == View.VISIBLE) {
            answer.setVisibility(View.GONE);
            arrow.setRotation(0);
        } else {
            answer.setVisibility(View.VISIBLE);
            arrow.setRotation(180);
        }
    }

    /**
     * Initiates an email intent to send the user's query.
     *
     * @param query The user's query text to be sent.
     */
    private void sendQueryEmail(String query) {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:razataiab25.11@gmail.com"));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Query from App User");
        emailIntent.putExtra(Intent.EXTRA_TEXT, query);
        try {
            startActivity(Intent.createChooser(emailIntent, "Send email..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email client installed.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Configures the toolbar with a title, back button, and custom styling.
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Help and Support");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

            Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
            if (backIcon != null) {
                backIcon.setTint(ContextCompat.getColor(this, R.color.black));
                getSupportActionBar().setHomeAsUpIndicator(backIcon);
            }
        }

        toolbar.setTitleTextColor(ContextCompat.getColor(this, R.color.black));
        toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
        toolbar.setPopupTheme(R.style.ThemeOverlay_AppCompat_Light);
    }

    /**
     * Handles options item selection, specifically the back button functionality.
     *
     * @param item The menu item that was selected
     * @return true if the item was handled, false otherwise
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}