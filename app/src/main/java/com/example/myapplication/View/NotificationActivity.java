package com.example.myapplication.View;

import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.View.Adapters.NotificationAdapter;
import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity implements NotificationAdapter.OnEmptyListener {

    private RecyclerView recyclerViewNotifications;
    private TextView textEmptyState;
    private NotificationAdapter adapter;
    private SharedPreferences sharedPreferences;
    private List<String> notifications = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        Toolbar toolbar = findViewById(R.id.toolbar);
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Notifications");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));

        textEmptyState = findViewById(R.id.textEmptyState);
        recyclerViewNotifications = findViewById(R.id.recyclerViewNotifications);
        recyclerViewNotifications.setLayoutManager(new LinearLayoutManager(this));
        sharedPreferences = getSharedPreferences("loginPrefs", MODE_PRIVATE);

        notifications = getNotifications();
        adapter = new NotificationAdapter(notifications, new NotificationAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(String notification) {
                // Handle item click if needed
            }

            @Override
            public void onDeleteClick(int position) {
                notifications.remove(position);
                adapter.notifyItemRemoved(position);
                if (notifications.isEmpty()) {
                    onListEmpty();
                }
            }
        });
        adapter.setOnEmptyListener(this);
        recyclerViewNotifications.setAdapter(adapter);

        updateEmptyState();

        sharedPreferences.edit().putBoolean("hasPendingNotifications", false).apply();
    }

    private List<String> getNotifications() {
        List<String> notifications = new ArrayList<>();
        notifications.add("New event added: Tech Conference 2023");
        notifications.add("Reminder: Startup Pitch Night tomorrow");
        notifications.add("Profile updated successfully");
        return notifications;
    }

    private void updateEmptyState() {
        if (notifications.isEmpty()) {
            recyclerViewNotifications.setVisibility(View.GONE);
            textEmptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerViewNotifications.setVisibility(View.VISIBLE);
            textEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onListEmpty() {
        runOnUiThread(this::updateEmptyState);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}