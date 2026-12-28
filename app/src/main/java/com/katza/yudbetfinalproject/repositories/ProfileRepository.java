package com.katza.yudbetfinalproject.repositories;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.AggregateQuerySnapshot;
import com.google.firebase.firestore.AggregateSource;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.katza.yudbetfinalproject.callbacks.OnAccountDeleteListener;
import com.katza.yudbetfinalproject.callbacks.OnCountLoadedListener;
import com.katza.yudbetfinalproject.callbacks.OnImageUpdateListener;
import com.katza.yudbetfinalproject.callbacks.OnUserLoadedListener;

public class ProfileRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final String USERS_COLLECTION = "users";
    private static final String FAVORITE_ALBUM_COLLECTION = "likedAlbums";

    // 1. Fetch the user document (username, isBand, profileImage, etc.)
    public void getUserProfile(String uid, OnUserLoadedListener listener) {
        db.collection(USERS_COLLECTION)
                .document(uid)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if (documentSnapshot.exists()) {
                            listener.onSuccess(documentSnapshot);
                        } else {
                            listener.onError("User profile not found");
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        listener.onError(e.getMessage());
                    }
                });
    }
    // 2. Count documents in a subcollection ("follows" or "favoriteAlbums")
    public void getSubcollectionCount(String uid, String subcollectionName, OnCountLoadedListener listener) {
        db.collection(USERS_COLLECTION)
                .document(uid)
                .collection(subcollectionName)
                .count()
                .get(AggregateSource.SERVER)
                .addOnSuccessListener(new OnSuccessListener<AggregateQuerySnapshot>() {
                    @Override
                    public void onSuccess(AggregateQuerySnapshot snapshot) {
                        listener.onSuccess(snapshot.getCount());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        listener.onError(e.getMessage());
                    }
                });
    }
    // 3. Save/update only the Base64 profile image field
    public void updateProfileImage(String uid, String base64Image, OnImageUpdateListener listener) {
        db.collection(USERS_COLLECTION)
                .document(uid)
                .update("profileImage", base64Image)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        listener.onSuccess();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        listener.onError(e.getMessage());
                    }
                });
    }
    public void deleteUserData(String uid, OnAccountDeleteListener listener){
        db.collection(USERS_COLLECTION)
                .document(uid)
                .collection(FAVORITE_ALBUM_COLLECTION)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        WriteBatch batch = db.batch();
                        for(DocumentSnapshot doc: queryDocumentSnapshots.getDocuments())
                        {
                            batch.delete(doc.getReference());
                        }
                        batch.delete(db.collection(USERS_COLLECTION).document(uid));
                        batch.commit().addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                listener.onSuccess();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                listener.onError(e.getMessage());
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                listener.onError(e.getMessage());
                            }
                        });
                    }
                });
    }

}
