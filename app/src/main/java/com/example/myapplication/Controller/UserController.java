package com.example.myapplication.Controller;

import androidx.annotation.NonNull;
import com.example.myapplication.Data.FirebaseService;
import com.example.myapplication.Model.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller class for managing user data.
 * This class provides methods to get and save user profiles, as well as to manage saved events.
 */
public class UserController {
    private final FirebaseService firebaseService;
    private final DatabaseReference dbRef;

    /**
     * Constructs a UserController instance.
     * Initializes the Firebase service and sets up the database reference for users.
     */
    public UserController() {
        firebaseService = new FirebaseService();
        dbRef = firebaseService.getDatabaseReference().child("users");
    }

    /**
     * Retrieves the profile of the current user.
     *
     * @param callback The callback to handle the result of the operation.
     */
    public void getUserProfile(UserCallback callback) {
        String userId = firebaseService.getAuth().getCurrentUser().getUid();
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

    /**
     * Saves the profile of the current user.
     *
     * @param user The user profile to save.
     * @param callback The callback to handle the result of the operation.
     */
    public void saveUserProfile(User user, SaveUserCallback callback) {
        String userId = firebaseService.getAuth().getCurrentUser().getUid();
        dbRef.child(userId).setValue(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    /**
     * Saves an event for the current user.
     *
     * @param eventId The ID of the event to save.
     * @param callback The callback to handle the result of the operation.
     */
    public void saveEvent(String eventId, SaveEventCallback callback) {
        String userId = firebaseService.getAuth().getCurrentUser().getUid();
        DatabaseReference savedEventsRef = dbRef.child(userId).child("savedEvents");
        savedEventsRef.child(eventId).setValue(true)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    /**
     * Retrieves the list of saved event IDs for the current user.
     *
     * @param callback The callback to handle the result of the operation.
     */
    public void getSavedEvents(GetSavedEventsCallback callback) {
        String userId = firebaseService.getAuth().getCurrentUser().getUid();
        DatabaseReference savedEventsRef = dbRef.child(userId).child("savedEvents");
        savedEventsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<String> eventIds = new ArrayList<>();
                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    eventIds.add(childSnapshot.getKey());
                }
                callback.onSuccess(eventIds);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    /**
     * Deletes a saved event for the current user.
     *
     * @param eventId The ID of the event to delete.
     * @param callback The callback to handle the result of the operation.
     */
    public void deleteSavedEvent(String eventId, DeleteSavedEventCallback callback) {
        String userId = firebaseService.getAuth().getCurrentUser().getUid();
        DatabaseReference savedEventsRef = dbRef.child(userId).child("savedEvents").child(eventId);
        savedEventsRef.removeValue()
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    /**
     * Callback interface for user profile retrieval.
     */
    public interface UserCallback {
        /**
         * Called when the operation is successful.
         *
         * @param user The retrieved user profile.
         */
        void onSuccess(User user);

        /**
         * Called when the operation fails.
         *
         * @param error The error message.
         */
        void onFailure(String error);
    }

    /**
     * Callback interface for saving user profile.
     */
    public interface SaveUserCallback {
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

    /**
     * Callback interface for saving an event.
     */
    public interface SaveEventCallback {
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

    /**
     * Callback interface for retrieving saved events.
     */
    public interface GetSavedEventsCallback {
        /**
         * Called when the operation is successful.
         *
         * @param eventIds The list of saved event IDs.
         */
        void onSuccess(List<String> eventIds);

        /**
         * Called when the operation fails.
         *
         * @param error The error message.
         */
        void onFailure(String error);
    }

    /**
     * Callback interface for deleting a saved event.
     */
    public interface DeleteSavedEventCallback {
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