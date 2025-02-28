package com.example.myapplication.View;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;
import com.example.myapplication.Model.Company;

public class CompanyDetailsActivity extends AppCompatActivity {
    private TextView textViewCompanyName, textViewCompanyField, textViewCompanyDescription,
            textViewApplicationRequirements, textViewHeadquarters;
    private Button buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_details);

        textViewCompanyName = findViewById(R.id.textViewCompanyName);
        textViewCompanyField = findViewById(R.id.textViewCompanyField);
        textViewCompanyDescription = findViewById(R.id.textViewCompanyDescription);
        textViewApplicationRequirements = findViewById(R.id.textViewApplicationRequirements);
        textViewHeadquarters = findViewById(R.id.textViewHeadquarters);
        buttonBack = findViewById(R.id.buttonBack);

        Company company = (Company) getIntent().getSerializableExtra("company");
        if (company != null) {
            textViewCompanyName.setText(company.getName());
            textViewCompanyField.setText("Industry: " + (company.getField() != null ? company.getField() : "Not specified"));
            textViewCompanyDescription.setText("Description: " + (company.getDescription() != null ? company.getDescription() : "Not specified"));
            textViewApplicationRequirements.setText("Application Requirements: " + (company.getApplicationRequirements() != null ? company.getApplicationRequirements() : "Not specified"));
            textViewHeadquarters.setText("Headquarters: " + (company.getHeadquarters() != null ? company.getHeadquarters() : "Not specified"));
        }

        buttonBack.setOnClickListener(v -> finish());
    }
}