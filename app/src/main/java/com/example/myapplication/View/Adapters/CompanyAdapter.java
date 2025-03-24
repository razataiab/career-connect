package com.example.myapplication.View.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.Utils.FileUtil;
import com.example.myapplication.R;
import com.example.myapplication.Model.Company;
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

        holder.imageViewDownload.setOnClickListener(v -> FileUtil.downloadCompanyDetails(holder.itemView.getContext(), company));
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
}