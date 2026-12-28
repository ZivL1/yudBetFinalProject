package com.katza.yudbetfinalproject.viewmodels;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.katza.yudbetfinalproject.callbacks.OnAccountDeleteListener;
import com.katza.yudbetfinalproject.callbacks.OnCountLoadedListener;
import com.katza.yudbetfinalproject.callbacks.OnImageUpdateListener;
import com.katza.yudbetfinalproject.callbacks.OnUserLoadedListener;
import com.katza.yudbetfinalproject.repositories.ProfileRepository;

public class ProfileViewModel extends ViewModel {
    private final ProfileRepository repository = new ProfileRepository();

    private final MutableLiveData<String> username = new MutableLiveData<>();
    private final MutableLiveData<String> profileImageBase64 = new MutableLiveData<>();
    private final MutableLiveData<Long> followsCount = new MutableLiveData<>(0L);
    private final MutableLiveData<Long> favoriteAlbumsCount = new MutableLiveData<>(0L);
    private final MutableLiveData<String> statusMessage = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> accountDeleted = new MutableLiveData<>(false);
    private String SUBCOLLECTION_NAME = "likedAlbums";

    // Tracks how many Firestore requests are currently running
    private int pendingRequests = 0;

    public LiveData<String> getUsername() {
        return username;
    }
    public LiveData<Boolean> getAccountDeleted() { return accountDeleted; }

    public LiveData<String> getProfileImageBase64() {
        return profileImageBase64;
    }

    public LiveData<Long> getFollowsCount() {
        return followsCount;
    }

    public LiveData<Long> getFavoriteAlbumsCount() {
        return favoriteAlbumsCount;
    }

    public LiveData<String> getStatusMessage() {
        return statusMessage;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    private void startRequest() {
        pendingRequests++;
        isLoading.setValue(true);
    }

    private void finishRequest() {
        pendingRequests = Math.max(0, pendingRequests - 1);
        if (pendingRequests == 0) {
            isLoading.setValue(false);
        }
    }
    public void deleteUserAccount(FirebaseUser user) {
        if (user == null) {
            errorMessage.setValue("No logged-in user found.");
            return;
        }

        //for the loading bar
        startRequest();
        String uid = user.getUid();

        // Step 1: Delete the Firestore document first
        repository.deleteUserData(uid, new OnAccountDeleteListener() {
            @Override
            public void onSuccess() {
                // Step 2: Delete the Firebase Auth account
                user.delete()
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                finishRequest();
                                accountDeleted.setValue(true);
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                finishRequest();
                                errorMessage.setValue("Please log out and log back in before deleting your account.");
                            }
                        });
            }

            @Override
            public void onError(String error) {
                finishRequest();
                errorMessage.setValue("Failed to delete profile data: " + error);
            }
        });
    }
    public void loadProfileData(String uid) {
        // Request 1: User document
        startRequest();
        repository.getUserProfile(uid, new OnUserLoadedListener() {
            @Override
            public void onSuccess(DocumentSnapshot doc) {
                String name = doc.getString("username");
                if(name==null||name.trim().isEmpty()){
                    name = doc.getString("bandName");
                }
                String image = doc.getString("profileImage");
                if (name != null) username.setValue(name);
                if (image != null) profileImageBase64.setValue(image);
                finishRequest();
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
                finishRequest();
            }
        });

        // Request 2: Follows count
        startRequest();
        repository.getSubcollectionCount(uid, "follows", new OnCountLoadedListener() {
            @Override
            public void onSuccess(long count) {
                followsCount.setValue(count);
                finishRequest();
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
                finishRequest();
            }
        });
        // Request 3: Favorite albums count
        startRequest();
        repository.getSubcollectionCount(uid, SUBCOLLECTION_NAME, new OnCountLoadedListener() {
            @Override
            public void onSuccess(long count) {
                favoriteAlbumsCount.setValue(count);
                finishRequest();
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
                finishRequest();
            }
        });
    }
    public void updateProfileImage(String uid, String base64Image) {
        startRequest();
        repository.updateProfileImage(uid, base64Image, new OnImageUpdateListener() {
            @Override
            public void onSuccess() {
                profileImageBase64.setValue(base64Image);
                statusMessage.setValue("Profile photo updated!");
                finishRequest();
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue("Failed to save photo: " + error);
                finishRequest();
            }
        });
    }
}
