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

    public LoadAlbumViewModel() {
        loadAlbums();
    }

    public LiveData<List<Album>> getAlbums() {
        return albums;
    }

    public void loadAlbums() {
        repository.fetchAllAlbums(albums);
    }
}