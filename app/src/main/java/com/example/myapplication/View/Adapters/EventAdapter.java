package com.example.myapplication.View.Adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.EventDetailsActivity;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    private List<Event> events;
    private int layoutResId;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
    private OnSaveClickListener saveClickListener;
    private OnDeleteClickListener deleteClickListener;

    public EventAdapter(List<Event> events, int layoutResId) {
        this.events = events;
        this.layoutResId = layoutResId;
    }

    public void setOnSaveClickListener(OnSaveClickListener listener) {
        this.saveClickListener = listener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteClickListener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutResId, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);
        holder.textViewName.setText(event.getName());
        holder.textViewDate.setText(dateFormat.format(event.getDate()));
        holder.textViewEventLocation.setText(event.getLocation());

        // Handle item_event_dashboard layout
        if (layoutResId == R.layout.item_event_dashboard) {
            if (saveClickListener != null) {
                holder.imageViewSave.setVisibility(View.VISIBLE);
                holder.imageViewSave.setOnClickListener(v -> saveClickListener.onSaveClick(event));
            } else {
                holder.imageViewSave.setVisibility(View.GONE);
            }
        }

        // Handle item_event layout
        else if (layoutResId == R.layout.item_event) {
            if (deleteClickListener != null) {
                holder.imageViewDelete.setVisibility(View.VISIBLE);
                holder.imageViewDelete.setOnClickListener(v -> deleteClickListener.onDeleteClick(event));
            } else {
                holder.imageViewDelete.setVisibility(View.GONE);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), EventDetailsActivity.class);
            intent.putExtra("event", event);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName, textViewDate, textViewEventLocation;
        ImageView imageViewSave, imageViewDelete;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            textViewEventLocation = itemView.findViewById(R.id.textViewEventLocation);
            imageViewSave = itemView.findViewById(R.id.imageViewSave);
            imageViewDelete = itemView.findViewById(R.id.imageViewDelete);
        }
    }

    public interface OnSaveClickListener {
        void onSaveClick(Event event);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Event event);
    }
}