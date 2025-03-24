package com.example.myapplication.Data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Service class for Firebase operations.
 * Provides access to Firebase authentication and database references.
 */
public class FirebaseService {
    private final FirebaseAuth mAuth;
    private final DatabaseReference db;

    /**
     * Constructs a FirebaseService instance.
     * Initializes Firebase authentication and database reference.
     */
    public FirebaseService() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseDatabase.getInstance("https://career-connect-668f6-default-rtdb.firebaseio.com/").getReference();
    }

    /**
     * Gets the Firebase authentication instance.
     *
     * @return The FirebaseAuth instance.
     */
    public FirebaseAuth getAuth() {
        return mAuth;
    }

    /**
     * Gets the Firebase database reference.
     *
     * @return The DatabaseReference instance.
     */
    public DatabaseReference getDatabaseReference() {
        return db;
    }
}