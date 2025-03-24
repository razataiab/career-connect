package com.example.myapplication.View;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.google.android.flexbox.FlexboxLayout;
import com.example.myapplication.R;

public class FilterActivity extends AppCompatActivity {

    private FlexboxLayout industryContainer;
    private EditText editTextLocation;
    private View buttonApply;
    private Toolbar toolbar;
    private RadioGroup dateRadioGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        // Toolbar setup
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Filters");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.ic_close);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));

        industryContainer = findViewById(R.id.industryContainer);
        editTextLocation = findViewById(R.id.editTextLocation);
        buttonApply = findViewById(R.id.buttonApply);
        dateRadioGroup = findViewById(R.id.dateRadioGroup);

        // Setup industry bubbles
        String[] industries = {"Engineering", "Science", "Technology"};
        for (String industry : industries) {
            TextView bubble = new TextView(this);
            bubble.setText(industry);
            bubble.setBackgroundResource(R.drawable.rounded_bubble);
            bubble.setPadding(24, 12, 24, 12); // Increased padding for bigger size
            bubble.setTextColor(getResources().getColor(android.R.color.black));
            bubble.setTag(false);
            bubble.setOnClickListener(v -> {
                boolean selected = !(boolean) v.getTag();
                v.setTag(selected);
                v.setBackgroundResource(selected ? R.drawable.rounded_bubble_light_blue : R.drawable.rounded_bubble);
            });

            // Add margin between bubbles
            FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 8, 8, 8);
            bubble.setLayoutParams(params);

            industryContainer.addView(bubble);
        }

        buttonApply.setOnClickListener(v -> applyFilters());
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    private void applyFilters() {
        Intent resultIntent = new Intent();

        // Collect selected industries
        StringBuilder selectedIndustries = new StringBuilder();
        for (int i = 0; i < industryContainer.getChildCount(); i++) {
            TextView bubble = (TextView) industryContainer.getChildAt(i);
            if ((boolean) bubble.getTag()) {
                if (selectedIndustries.length() > 0) {
                    selectedIndustries.append(",");
                }
                selectedIndustries.append(bubble.getText());
            }
        }
        resultIntent.putExtra("industry", selectedIndustries.toString());

        // Collect location
        resultIntent.putExtra("location", editTextLocation.getText().toString().trim());

        // Collect selected date
        int selectedId = dateRadioGroup.getCheckedRadioButtonId();
        if (selectedId != -1) {
            RadioButton selectedRadioButton = findViewById(selectedId);
            resultIntent.putExtra("date", selectedRadioButton.getText().toString());
        }

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}