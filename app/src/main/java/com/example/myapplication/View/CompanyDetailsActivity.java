package com.example.myapplication.View;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.example.myapplication.R;
import com.example.myapplication.Model.Company;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class CompanyDetailsActivity extends AppCompatActivity {
    private TextView textViewCompanyName, textViewCompanyField, textViewFoundedYear, textViewEmployeeCount,
            briefHeader, briefContent, historyHeader, historyContent, companyFunctionsHeader, companyFunctionsContent,
            textViewHeadquarters, textViewOpenMap, textViewWebsite;
    private RelativeLayout requirementsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_details);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Company Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(this, UserDashboardActivity.class));
                return true;
            } else if (itemId == R.id.navigation_search) {
                return true;
            } else if (itemId == R.id.navigation_create_reminder) {
                startActivity(new Intent(this, CreateReminderActivity.class));
                return true;
            } else if (itemId == R.id.navigation_reminder_list) {
                startActivity(new Intent(this, ReminderListActivity.class));
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });

        // Initialize views
        textViewCompanyName = findViewById(R.id.textViewCompanyName);
        textViewCompanyField = findViewById(R.id.textViewCompanyField);
        textViewFoundedYear = findViewById(R.id.textViewFoundedYear);
        textViewEmployeeCount = findViewById(R.id.textViewEmployeeCount);
        briefHeader = findViewById(R.id.briefHeader);
        briefContent = findViewById(R.id.briefContent);
        historyHeader = findViewById(R.id.historyHeader);
        historyContent = findViewById(R.id.historyContent);
        companyFunctionsHeader = findViewById(R.id.companyFunctionsHeader);
        companyFunctionsContent = findViewById(R.id.companyFunctionsContent);
        requirementsLayout = findViewById(R.id.requirementsLayout);
        textViewHeadquarters = findViewById(R.id.textViewHeadquarters);
        textViewOpenMap = findViewById(R.id.textViewOpenMap);
        textViewWebsite = findViewById(R.id.textViewWebsite);

        // Get company data
        Company company = (Company) getIntent().getSerializableExtra("company");
        if (company != null) {
            textViewCompanyName.setText(company.getName());
            textViewCompanyField.setText("Industry: " + (company.getField() != null ? company.getField() : "Not specified"));
            textViewFoundedYear.setText(company.getFounded() != null ? company.getFounded() : "Not specified");
            textViewEmployeeCount.setText(company.getEmployees() != null ? company.getEmployees() : "Not specified");

            // Set collapsible sections
            briefContent.setText(company.getBrief() != null ? company.getBrief() : "No brief available");
            historyContent.setText(company.getHistory() != null ? company.getHistory() : "No history available");
            companyFunctionsContent.setText(company.getCompanyFunctions() != null ? company.getCompanyFunctions() : "No company functions available");

            // Expand sections for first three companies by default
            if (company.getId().equals("1") || company.getId().equals("2") || company.getId().equals("3")) {
                briefContent.setVisibility(View.VISIBLE);
                historyContent.setVisibility(View.VISIBLE);
                companyFunctionsContent.setVisibility(View.VISIBLE);
            } else {
                briefContent.setVisibility(View.GONE);
                historyContent.setVisibility(View.GONE);
                companyFunctionsContent.setVisibility(View.GONE);
            }

            // Set up collapsible functionality
            briefHeader.setOnClickListener(v -> toggleVisibility(briefContent));
            historyHeader.setOnClickListener(v -> toggleVisibility(historyContent));
            companyFunctionsHeader.setOnClickListener(v -> toggleVisibility(companyFunctionsContent));

            // Application requirements as bullet points
            String requirements = company.getApplicationRequirements();
            if (requirements != null && !requirements.isEmpty()) {
                String[] reqList = requirements.split(",\\s*");
                for (String req : reqList) {
                    TextView tv = new TextView(this);
                    tv.setText("• " + req.trim());
                    tv.setTextSize(16);
                    tv.setTextColor(getResources().getColor(R.color.black));
                    requirementsLayout.addView(tv);
                }
            } else {
                TextView tv = new TextView(this);
                tv.setText("• No requirements specified");
                tv.setTextSize(16);
                tv.setTextColor(getResources().getColor(R.color.black));
                requirementsLayout.addView(tv);
            }

            // Headquarters
            textViewHeadquarters.setText(company.getHeadquarters() != null ? company.getHeadquarters() : "Not specified");
            textViewOpenMap.setOnClickListener(v -> {
                String location = company.getHeadquarters();
                if (location != null && !location.isEmpty()) {
                    String uri = "geo:0,0?q=" + Uri.encode(location);
                    Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                    mapIntent.setPackage("com.google.android.apps.maps");
                    if (mapIntent.resolveActivity(getPackageManager()) != null) {
                        startActivity(mapIntent);
                    } else {
                        Toast.makeText(this, "Google Maps not installed", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // Website
            textViewWebsite.setText(company.getWebsite() != null ? company.getWebsite() : "Not specified");
        }
    }

    private void toggleVisibility(View view) {
        if (view.getVisibility() == View.VISIBLE) {
            view.setVisibility(View.GONE);
        } else {
            view.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}