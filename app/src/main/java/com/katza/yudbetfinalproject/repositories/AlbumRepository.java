package com.katza.yudbetfinalproject.repositories;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.katza.yudbetfinalproject.models.Album;

public class AlbumRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private static final String ALBUMS_COLLECTION = "albums";
    private static final String USERS_COLLECTION = "users";

    public void addAlbum(Album album, MutableLiveData<Boolean> isSuccess, MutableLiveData<String> errorMessage) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            errorMessage.setValue("User not logged in");
            return;
        }

        String uid = user.getUid();

        db.collection(USERS_COLLECTION).document(uid).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot userDoc) {
                        String bandName;
                        if (userDoc.exists()) bandName = userDoc.getString("bandName");
                        else bandName = null;
                        if (bandName == null || bandName.isEmpty()) {
                            if (user.getDisplayName() != null) bandName = user.getDisplayName();
                            else bandName = "Unknown Band";
                        }

                        DocumentReference newAlbumRef = db.collection(ALBUMS_COLLECTION).document();
                        album.setAlbumId(newAlbumRef.getId());
                        album.setBandId(uid);
                        album.setBandName(bandName);

                        newAlbumRef.set(album)
                                .addOnSuccessListener(unused -> isSuccess.setValue(true))
                                .addOnFailureListener(e -> errorMessage.setValue(e.getMessage()));
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        errorMessage.setValue(e.getMessage());
                    }
                });
    }
}