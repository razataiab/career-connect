package com.example.myapplication.View.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import java.util.List;

public class CompanyNameAdapter extends RecyclerView.Adapter<CompanyNameAdapter.CompanyNameViewHolder> {
    private List<String> companyNames;

    public CompanyNameAdapter(List<String> companyNames) {
        this.companyNames = companyNames;
    }

    @NonNull
    @Override
    public CompanyNameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_company_name, parent, false);
        return new CompanyNameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompanyNameViewHolder holder, int position) {
        String companyName = companyNames.get(position);
        holder.companyName.setText(companyName);
    }

    @Override
    public int getItemCount() {
        return companyNames.size();
    }

    static class CompanyNameViewHolder extends RecyclerView.ViewHolder {
        TextView companyName;

        public CompanyNameViewHolder(@NonNull View itemView) {
            super(itemView);
            companyName = itemView.findViewById(R.id.textViewCompanyName);
        }
    }
}