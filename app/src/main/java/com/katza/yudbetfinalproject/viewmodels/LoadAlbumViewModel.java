package com.katza.yudbetfinalproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.yudbetfinalproject.models.Album;
import com.katza.yudbetfinalproject.repositories.AlbumRepository;

import java.util.List;

public class LoadAlbumViewModel extends ViewModel {
    private final AlbumRepository repository = new AlbumRepository();
    private final MutableLiveData<List<Album>> albums = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public LoadAlbumViewModel() {
        loadAlbums();
    }

    public LiveData<List<Album>> getAlbums() {
        return albums;
    }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void loadAlbums() {
        if (Boolean.TRUE.equals(isLoading.getValue())) {
            return; // Prevent duplicate Firebase calls if already loading
        }
        errorMessage.setValue("");
        isLoading.setValue(true); // Turn on loading state
        repository.fetchAllAlbums(albums,isLoading,errorMessage);
    }
}