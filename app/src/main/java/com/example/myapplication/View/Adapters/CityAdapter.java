package com.example.myapplication.View.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;

import java.util.ArrayList;
import java.util.List;

public class CityAdapter extends RecyclerView.Adapter<CityAdapter.CityViewHolder> {

    private List<String> cities;
    private List<String> filteredCities;
    private OnCityClickListener listener;

    public CityAdapter(List<String> cities, OnCityClickListener listener) {
        this.cities = cities;
        this.filteredCities = new ArrayList<>(cities);
        this.listener = listener;
    }

    @NonNull
    @Override
    public CityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        return new CityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CityViewHolder holder, int position) {
        String city = filteredCities.get(position);
        holder.textViewCity.setText(city);
        holder.itemView.setOnClickListener(v -> listener.onCityClick(city));
    }

    @Override
    public int getItemCount() {
        return filteredCities.size();
    }

    public void filter(String query) {
        filteredCities.clear();
        if (query.isEmpty()) {
            filteredCities.addAll(cities);
        } else {
            for (String city : cities) {
                if (city.toLowerCase().contains(query.toLowerCase())) {
                    filteredCities.add(city);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class CityViewHolder extends RecyclerView.ViewHolder {
        TextView textViewCity;

        public CityViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewCity = itemView.findViewById(android.R.id.text1);
        }
    }

    public interface OnCityClickListener {
        void onCityClick(String city);
    }
}