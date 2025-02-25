package com.example.myapplication.Controller;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.example.myapplication.Model.Reminder;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReminderController {
    private final DatabaseReference db;
    private final String userId;

    public ReminderController() {
        db = FirebaseDatabase.getInstance("https://career-connect-668f6-default-rtdb.firebaseio.com/").getReference("Reminders");
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    public void getUpcomingReminders(ReminderCallback callback) {
        long nowInMillis = System.currentTimeMillis();
        Query query = db.child("users").child(userId).child("reminders")
                .orderByChild("date")
                .startAt(nowInMillis + 1); // Start after current time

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

    public void getPastReminders(ReminderCallback callback) {
        long nowInMillis = System.currentTimeMillis();
        Query query = db.child("users").child(userId).child("reminders")
                .orderByChild("date")
                .endAt(nowInMillis); // Include current time and past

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

    public void addReminder(Reminder reminder, AddReminderCallback callback) {
        DatabaseReference newReminderRef = db.child("users").child(userId).child("reminders").push();
        newReminderRef.setValue(reminder)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public interface ReminderCallback {
        void onSuccess(List<Reminder> reminders);
        void onFailure(String error);
    }

    public interface AddReminderCallback {
        void onSuccess();
        void onFailure(String error);
    }
}