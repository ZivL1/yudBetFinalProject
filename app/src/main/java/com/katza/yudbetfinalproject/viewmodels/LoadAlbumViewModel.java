package com.katza.yudbetfinalproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.yudbetfinalproject.models.Album;
import com.katza.yudbetfinalproject.repositories.AlbumRepository;

import java.util.ArrayList;
import java.util.List;

public class LoadAlbumViewModel extends ViewModel {
    private final AlbumRepository repository = new AlbumRepository();
    private final MutableLiveData<List<Album>> albums = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private String currentQuery = "";
    private List<Album> allAlbums = new ArrayList<>();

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
        repository.fetchAllAlbums(allAlbums,albums,isLoading,errorMessage);
    }

    public void searchAlbums(String query){
        if(query!=null && !query.isEmpty()){
            currentQuery = query.trim().toLowerCase();
        }else{
            currentQuery = "";
        }
        applyFilter();
    }

    private void applyFilter() {
        if(currentQuery.isEmpty()){
            albums.setValue(new ArrayList<>(allAlbums));
            return;
        }

        List<Album> filtered = new ArrayList<>();
        for(Album album : allAlbums){
            boolean matchesAlbum = album.getAlbumName()!=null && album.getAlbumName().trim().toLowerCase().contains(currentQuery);
            boolean matchesBand = album.getBandName()!=null && album.getBandName().trim().toLowerCase().contains(currentQuery);
            boolean matchesGenre = false;
            List<String> genre = album.getGenres();
            if(genre!=null) {
                for (int i = 0; i < genre.size() && !matchesGenre; i++) {
                    if (genre.get(i).trim().toLowerCase().contains(currentQuery)) {
                        matchesGenre = true;
                    }
                }
            }


            if(matchesAlbum||matchesBand||matchesGenre){
                filtered.add(album);
            }
        }
        albums.setValue(filtered);
    }
}