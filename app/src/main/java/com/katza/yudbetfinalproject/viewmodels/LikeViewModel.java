package com.katza.yudbetfinalproject.viewmodels;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.yudbetfinalproject.models.Album;
import com.katza.yudbetfinalproject.repositories.LikeRepository;

public class LikeViewModel extends ViewModel {
    private final LikeRepository repository = new LikeRepository();
    private final MutableLiveData<Boolean> isLiked = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public MutableLiveData<Boolean> getIsLiked() {
        return isLiked;
    }

    public MutableLiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }
    public void checkIfLiked(String albumId){
        repository.checkIfLiked(albumId,isLiked,isLoading,errorMessage);
    }
    public void toggleLike(Album album){
        if(Boolean.TRUE.equals(isLoading.getValue())){
            return;
        }
        boolean currentlyLiked = Boolean.TRUE.equals(isLiked.getValue());//because mutable live data can hold true, false and null
        repository.toggleLike(album,currentlyLiked,isLiked,isLoading,errorMessage);
    }
}
