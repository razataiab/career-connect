package com.example.myapplication.View.Adapters;

import android.content.Context;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.Model.Company;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CompanyAdapter extends RecyclerView.Adapter<CompanyAdapter.CompanyViewHolder> {
    private List<Company> companies;
    private OnCompanyClickListener listener;

    public CompanyAdapter(List<Company> companies, OnCompanyClickListener listener) {
        this.companies = companies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CompanyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_company, parent, false);
        return new CompanyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompanyViewHolder holder, int position) {
        Company company = companies.get(position);
        holder.companyName.setText(company.getName());
        holder.companyDescription.setText(company.getDescription());

        if (listener != null) {
            holder.itemView.setOnClickListener(v -> listener.onCompanyClick(company));
        } else {
            holder.itemView.setOnClickListener(null);
        }

        holder.imageViewDownload.setOnClickListener(v -> {
            downloadCompanyDetails(company, holder.itemView.getContext());
        });
    }

    @Override
    public int getItemCount() {
        return companies.size();
    }

    static class CompanyViewHolder extends RecyclerView.ViewHolder {
        TextView companyName, companyDescription;
        ImageView imageViewDownload;

        public CompanyViewHolder(@NonNull View itemView) {
            super(itemView);
            companyName = itemView.findViewById(R.id.textViewCompanyName);
            companyDescription = itemView.findViewById(R.id.textViewCompanyDescription);
            imageViewDownload = itemView.findViewById(R.id.imageViewDownload);
        }
    }

    public interface OnCompanyClickListener {
        void onCompanyClick(Company company);
    }

    private void downloadCompanyDetails(Company company, Context context) {
        String fileName = company.getName() + ".txt";
        String content = "Company Name: " + company.getName() + "\n" +
                "Description: " + company.getDescription() + "\n" +
                "Field: " + company.getField() + "\n" +
                "Headquarters: " + company.getHeadquarters() + "\n" +
                "Founded: " + company.getFounded() + "\n" +
                "Employees: " + company.getEmployees() + "\n" +
                "Brief: " + company.getBrief() + "\n" +
                "History: " + company.getHistory() + "\n" +
                "Company Functions: " + company.getCompanyFunctions() + "\n" +
                "Website: " + company.getWebsite();

        try {
            File downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (downloadsDir == null) {
                downloadsDir = context.getFilesDir();
            }
            File file = new File(downloadsDir, fileName);
            FileWriter writer = new FileWriter(file);
            writer.write(content);
            writer.close();
            Toast.makeText(context, "Company details downloaded to " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(context, "Error downloading company details", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}