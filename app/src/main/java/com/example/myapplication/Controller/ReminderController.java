package com.example.myapplication.Controller;

import androidx.annotation.NonNull;
import com.example.myapplication.Data.FirebaseService;
import com.example.myapplication.Model.Reminder;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller class for managing reminders.
 * This class provides methods to retrieve upcoming and past reminders from Firebase,
 * as well as to add new reminders.
 */
public class ReminderController {
    private final DatabaseReference db;
    private final String userId;
    private final FirebaseService firebaseService;

    /**
     * Constructs a ReminderController instance.
     * Initializes the Firebase service and sets up the database reference for reminders.
     */
    public ReminderController() {
        firebaseService = new FirebaseService();
        db = firebaseService.getDatabaseReference().child("Reminders");
        userId = firebaseService.getAuth().getCurrentUser().getUid();
    }

    /**
     * Retrieves upcoming reminders for the current user.
     *
     * @param callback The callback to handle the result of the operation.
     */
    public void getUpcomingReminders(ReminderCallback callback) {
        long nowInMillis = System.currentTimeMillis();
        Query query = db.child("users").child(userId).child("reminders")
                .orderByChild("date")
                .startAt(nowInMillis + 1);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<Reminder> reminders = new ArrayList<>();
                for (DataSnapshot reminderSnapshot : dataSnapshot.getChildren()) {
                    Reminder reminder = reminderSnapshot.getValue(Reminder.class);
                    if (reminder != null) {
                        reminder.setId(reminderSnapshot.getKey());
                        reminders.add(reminder);
                    }
                }
                callback.onSuccess(reminders);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                callback.onFailure(databaseError.getMessage());
            }
        });
    }

    /**
     * Retrieves past reminders for the current user.
     *
     * @param callback The callback to handle the result of the operation.
     */
    public void getPastReminders(ReminderCallback callback) {
        long nowInMillis = System.currentTimeMillis();
        Query query = db.child("users").child(userId).child("reminders")
                .orderByChild("date")
                .endAt(nowInMillis);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<Reminder> reminders = new ArrayList<>();
                for (DataSnapshot reminderSnapshot : dataSnapshot.getChildren()) {
                    Reminder reminder = reminderSnapshot.getValue(Reminder.class);
                    if (reminder != null) {
                        reminder.setId(reminderSnapshot.getKey());
                        reminders.add(reminder);
                    }
                }
                callback.onSuccess(reminders);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                callback.onFailure(databaseError.getMessage());
            }
        });
    }

    /**
     * Adds a new reminder for the current user.
     *
     * @param reminder The reminder to add.
     * @param callback The callback to handle the result of the operation.
     */
    public void addReminder(Reminder reminder, AddReminderCallback callback) {
        DatabaseReference newReminderRef = db.child("users").child(userId).child("reminders").push();
        newReminderRef.setValue(reminder)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    /**
     * Callback interface for reminder retrieval operations.
     */
    public interface ReminderCallback {
        /**
         * Called when the operation is successful.
         *
         * @param reminders The list of reminders retrieved.
         */
        void onSuccess(List<Reminder> reminders);

        /**
         * Called when the operation fails.
         *
         * @param error The error message.
         */
        void onFailure(String error);
    }

    /**
     * Callback interface for adding a reminder.
     */
    public interface AddReminderCallback {
        /**
         * Called when the operation is successful.
         */
        void onSuccess();

        /**
         * Called when the operation fails.
         *
         * @param error The error message.
         */
        void onFailure(String error);
    }
}