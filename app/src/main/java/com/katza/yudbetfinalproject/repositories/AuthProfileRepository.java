package com.katza.yudbetfinalproject.repositories;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.katza.yudbetfinalproject.callbacks.SaveCallback;

import java.util.Map;

public class AuthProfileRepository {

    private static AuthProfileRepository instance;
    private static final String USER_COLLECTION_NAME = "users";

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    private AuthProfileRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    public static synchronized AuthProfileRepository getInstance() {
        if (instance == null) {
            instance = new AuthProfileRepository();
        }
        return instance;
    }

    public void saveUserProfile(@NonNull Map<String, Object> profileData, @NonNull SaveCallback callback) {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            callback.onError("No authenticated user found");
            return;
        }

        String uid = currentUser.getUid();
        db.collection(USER_COLLECTION_NAME)
                .document(uid)
                .set(profileData)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        callback.onSuccess();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError("Error try again later");
                    }
                });
    }
}