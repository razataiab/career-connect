package com.example.myapplication.Controller;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.example.myapplication.Model.User;

import java.util.ArrayList;
import java.util.List;

public class UserController {
    private FirebaseAuth mAuth;
    private FirebaseDatabase database;
    private DatabaseReference dbRef;

    public UserController() {
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();
        dbRef = database.getReference("users");
    }

    public void getUserProfile(UserCallback callback) {
        String userId = mAuth.getCurrentUser().getUid();
        dbRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    callback.onSuccess(user);
                } else {
                    callback.onFailure("User profile not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    public void saveUserProfile(User user, SaveUserCallback callback) {
        String userId = mAuth.getCurrentUser().getUid();
        dbRef.child(userId).setValue(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void saveEvent(String eventId, SaveEventCallback callback) {
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference savedEventsRef = dbRef.child(userId).child("savedEvents");
        savedEventsRef.child(eventId).setValue(true) // Using a boolean flag to indicate saved events
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getSavedEvents(GetSavedEventsCallback callback) {
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference savedEventsRef = dbRef.child(userId).child("savedEvents");
        savedEventsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<String> eventIds = new ArrayList<>();
                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    eventIds.add(childSnapshot.getKey()); // Event IDs are stored as keys
                }
                callback.onSuccess(eventIds);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    public void deleteSavedEvent(String eventId, DeleteSavedEventCallback callback) {
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference savedEventsRef = dbRef.child(userId).child("savedEvents").child(eventId);
        savedEventsRef.removeValue()
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public interface UserCallback {
        void onSuccess(User user);
        void onFailure(String error);
    }

    public interface SaveUserCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public interface SaveEventCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public interface GetSavedEventsCallback {
        void onSuccess(List<String> eventIds);
        void onFailure(String error);
    }

    public interface DeleteSavedEventCallback {
        void onSuccess();
        void onFailure(String error);
    }
}