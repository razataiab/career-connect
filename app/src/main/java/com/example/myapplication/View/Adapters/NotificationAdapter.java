package com.example.myapplication.View.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    public interface OnEmptyListener {
        void onListEmpty();
    }

    private List<String> notifications;
    private final OnItemClickListener listener;
    private OnEmptyListener emptyListener;

    public NotificationAdapter(List<String> notifications, OnItemClickListener listener) {
        this.notifications = notifications;
        this.listener = listener;
    }

    public void setOnEmptyListener(OnEmptyListener listener) {
        this.emptyListener = listener;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notifications, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        holder.bind(notifications.get(position), listener);

        holder.imageViewDelete.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION) {
                notifications.remove(adapterPosition);
                notifyItemRemoved(adapterPosition);

                if (notifications.isEmpty() && emptyListener != null) {
                    emptyListener.onListEmpty();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView textViewNotification;
        ImageView imageViewDelete;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewNotification = itemView.findViewById(R.id.textViewNotification);
            imageViewDelete = itemView.findViewById(R.id.imageViewDelete);
        }

        public void bind(String notification, OnItemClickListener listener) {
            textViewNotification.setText(notification);
            itemView.setOnClickListener(v -> listener.onItemClick(notification));
        }
    }

    public interface OnItemClickListener {
        void onItemClick(String notification);
    }
}