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

public class LikeRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();

    private static final String USER_COLLECTION = "users";
    private static final String LIKED_ALBUMS_COLLECTION = "likedAlbums";

    private DocumentReference getLikeDocRef(String albumId){
        FirebaseUser user = mAuth.getCurrentUser();
        if(user==null ||albumId==null||albumId.isEmpty()){return null;}
        return db.collection(USER_COLLECTION).document(user.getUid()).collection(LIKED_ALBUMS_COLLECTION).document(albumId);
    }
    //check if the album is liked for when opening an album using view album activity
    public void checkIfLiked(String albumId, MutableLiveData<Boolean> isLiked,MutableLiveData<Boolean> isLoading,MutableLiveData<String> errorMessage){
        DocumentReference docRef = getLikeDocRef(albumId);
        if(docRef==null){
            isLiked.setValue(false);
            return;
        }

        isLoading.setValue(true);
        docRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                isLiked.setValue(documentSnapshot.exists());
                isLoading.setValue(false);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                errorMessage.setValue(e.getMessage());
                isLoading.setValue(false);
            }
        });
    }

    public void toggleLike(Album album, boolean currentlyLiked,
                           MutableLiveData<Boolean> isLiked,MutableLiveData<Boolean> isLoading,
                           MutableLiveData<String> errorMessage){
        if(album==null){
            return;
        }
        DocumentReference docRef = getLikeDocRef(album.getAlbumId());
        if(docRef==null){
            errorMessage.setValue("you must be logged in to like albums");
            return;
        }
        isLoading.setValue(true);
        if(currentlyLiked){
            docRef.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void unused) {
                    isLiked.setValue(false);
                    isLoading.setValue(false);
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    errorMessage.setValue(e.getMessage());
                    isLoading.setValue(false);
                }
            });
        }else{
            docRef.set(album).addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void unused) {
                    isLiked.setValue(true);
                    isLoading.setValue(false);
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    errorMessage.setValue(e.getMessage());
                    isLoading.setValue(false);
                }
            });
        }
    }
}
