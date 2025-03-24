package com.example.myapplication.View;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.EventController;
import com.example.myapplication.Controller.UserController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.EventAdapter;
import java.util.ArrayList;
import java.util.List;

/**
 * Activity for displaying a list of events saved by the user.
 * Allows users to view and delete saved events.
 */
public class SavedEventsActivity extends AppCompatActivity {
    private RecyclerView recyclerViewSavedEvents;
    private EventAdapter adapter;
    private UserController userController;
    private EventController eventController;

    /**
     * Called when the activity is first created.
     * Initializes UI components, sets up the toolbar, and loads saved events.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the most recent data supplied in onSaveInstanceState(Bundle).
     *                           Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_events);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Saved Events");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));

        recyclerViewSavedEvents = findViewById(R.id.recyclerViewSavedEvents);
        recyclerViewSavedEvents.setLayoutManager(new LinearLayoutManager(this));

        userController = new UserController();
        eventController = new EventController(this);

        loadSavedEvents();
    }

    /**
     * Loads the user's saved events and updates the RecyclerView.
     * Fetches event IDs from UserController and retrieves corresponding event details from EventController.
     */
    private void loadSavedEvents() {
        userController.getSavedEvents(new UserController.GetSavedEventsCallback() {
            @Override
            public void onSuccess(List<String> eventIds) {
                List<Event> savedEvents = new ArrayList<>();
                for (String eventId : eventIds) {
                    Event event = eventController.getEventById(eventId);
                    if (event != null) {
                        savedEvents.add(event);
                    }
                }
                adapter = new EventAdapter(savedEvents, R.layout.item_event);
                adapter.setOnDeleteClickListener(event -> {
                    userController.deleteSavedEvent(event.getId(), new UserController.DeleteSavedEventCallback() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(SavedEventsActivity.this, "Event deleted", Toast.LENGTH_SHORT).show();
                            loadSavedEvents();
                        }

                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(SavedEventsActivity.this, "Failed to delete event: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
                });
                recyclerViewSavedEvents.setAdapter(adapter);
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(SavedEventsActivity.this, "Failed to load saved events: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Handles selection of options menu items.
     * Processes the back button press to finish the activity.
     *
     * @param item The menu item that was selected.
     * @return true if the event was handled, false to allow further processing.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}