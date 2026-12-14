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
import com.google.firebase.firestore.QuerySnapshot;
import com.katza.yudbetfinalproject.models.Album;

import java.util.ArrayList;
import java.util.List;

public class AlbumRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private static final String ALBUMS_COLLECTION = "albums";
    private static final String USERS_COLLECTION = "users";

    public void addAlbum(Album album, MutableLiveData<Boolean> isSuccess,MutableLiveData<Boolean> isLoading, MutableLiveData<String> errorMessage) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            errorMessage.setValue("User not logged in");
            isLoading.setValue(false);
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
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        isSuccess.setValue(true);
                                        isLoading.setValue(false);
                                        errorMessage.setValue("");
                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        errorMessage.setValue(e.getMessage());
                                        isLoading.setValue(false);
                                    }
                                });

                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        errorMessage.setValue(e.getMessage());
                        isLoading.setValue(false);
                    }
                });
    }
    public void fetchAllAlbums(List<Album> allAlbums,MutableLiveData<List<Album>> albumsLiveData, MutableLiveData<Boolean> isLoading, MutableLiveData<String> errorMessage) {
        db.collection(ALBUMS_COLLECTION)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        List<Album> albumList = new ArrayList<>();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Album album = doc.toObject(Album.class);
                            if (album != null) {
                                // Ensure albumId matches the Firestore document ID
                                if (album.getAlbumId() == null || album.getAlbumId().isEmpty()) {
                                    album.setAlbumId(doc.getId());
                                }
                                albumList.add(album);
                            }
                        }
                        allAlbums.clear();
                        allAlbums.addAll(albumList);
                        albumsLiveData.setValue(albumList);
                        isLoading.setValue(false);
                        errorMessage.setValue("");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        allAlbums.clear();
                        albumsLiveData.setValue(new ArrayList<>());
                        isLoading.setValue(false);
                        errorMessage.setValue(e.getMessage());
                    }
                });
    }
}