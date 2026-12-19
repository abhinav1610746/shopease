package com.shopease.app.data.remote;

import android.content.Context;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

import java.util.List;

/**
 * Dual-mode Firebase gateway.
 * Automatically activates Cloud Mode when a valid app/google-services.json is configured.
 * Otherwise, safely reports firebaseEnabled = false so repositories use LocalStore fallback.
 */
public class FirebaseManager {
    private static final String TAG = "FirebaseManager";
    private static FirebaseManager instance;

    private boolean firebaseEnabled = false;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private FirebaseStorage storage;

    private FirebaseManager(Context context) {
        try {
            List<FirebaseApp> apps = FirebaseApp.getApps(context);
            if (apps != null && !apps.isEmpty()) {
                FirebaseApp app = apps.get(0);
                String projectId = app.getOptions().getProjectId();
                if (projectId != null && !projectId.isEmpty() && !projectId.contains("REPLACE_WITH")) {
                    auth = FirebaseAuth.getInstance();
                    firestore = FirebaseFirestore.getInstance();
                    storage = FirebaseStorage.getInstance();
                    firebaseEnabled = true;
                    Log.i(TAG, "Connected to Firebase project: " + projectId);
                    return;
                }
            }
            Log.i(TAG, "Firebase not configured. Running in persistent Local Demo Mode.");
        } catch (Throwable t) {
            firebaseEnabled = false;
            Log.w(TAG, "Firebase initialization skipped: " + t.getMessage());
        }
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new FirebaseManager(context.getApplicationContext());
        }
    }

    public static FirebaseManager getInstance() {
        return instance;
    }

    public boolean isFirebaseEnabled() {
        return firebaseEnabled && auth != null && firestore != null;
    }

    public FirebaseAuth getAuth() {
        return auth;
    }

    public FirebaseFirestore getFirestore() {
        return firestore;
    }

    public FirebaseStorage getStorage() {
        return storage;
    }
}
