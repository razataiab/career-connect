package com.example.myapplication.View;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;
import com.example.myapplication.Model.Company;

public class CompanyDetailsActivity extends AppCompatActivity {
    private TextView textViewCompanyName, textViewCompanyField, textViewCompanyDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_details);

        textViewCompanyName = findViewById(R.id.textViewCompanyName);
        textViewCompanyField = findViewById(R.id.textViewCompanyField);
        textViewCompanyDescription = findViewById(R.id.textViewCompanyDescription);

        Company company = (Company) getIntent().getSerializableExtra("company");
        if (company != null) {
            textViewCompanyName.setText(company.getName());
            textViewCompanyField.setText("Field: " + company.getField());
            textViewCompanyDescription.setText(company.getDescription());
        }
    }
}