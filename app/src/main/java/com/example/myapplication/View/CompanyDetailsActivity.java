package com.example.myapplication.View;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.widget.TextView;

import com.example.myapplication.R;
import com.example.myapplication.Model.Company;

public class CompanyDetailsActivity extends AppCompatActivity {
    private TextView textViewCompanyName, textViewCompanyField, textViewCompanyDescription,
            textViewApplicationRequirements, textViewHeadquarters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Company Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        textViewCompanyName = findViewById(R.id.textViewCompanyName);
        textViewCompanyField = findViewById(R.id.textViewCompanyField);
        textViewCompanyDescription = findViewById(R.id.textViewCompanyDescription);
        textViewApplicationRequirements = findViewById(R.id.textViewApplicationRequirements);
        textViewHeadquarters = findViewById(R.id.textViewHeadquarters);

        Company company = (Company) getIntent().getSerializableExtra("company");
        if (company != null) {
            textViewCompanyName.setText(company.getName());
            textViewCompanyField.setText("Industry: " + (company.getField() != null ? company.getField() : "Not specified"));
            textViewCompanyDescription.setText("Description: " + (company.getDescription() != null ? company.getDescription() : "Not specified"));
            textViewApplicationRequirements.setText("Application Requirements: " + (company.getApplicationRequirements() != null ? company.getApplicationRequirements() : "Not specified"));
            textViewHeadquarters.setText("Headquarters: " + (company.getHeadquarters() != null ? company.getHeadquarters() : "Not specified"));
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}