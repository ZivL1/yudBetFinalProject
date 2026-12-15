package com.katza.yudbetfinalproject.viewmodels;

import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.yudbetfinalproject.models.Album;
import com.katza.yudbetfinalproject.repositories.AlbumRepository;

import java.util.ArrayList;
import java.util.List;

public class AddAlbumViewModel extends ViewModel {
    private final AlbumRepository repository = new AlbumRepository();

    private final MutableLiveData<Boolean> isSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public LiveData<Boolean> getIsSuccess() { return isSuccess; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void saveAlbum(String name, String releaseDate, String genresInput,
                          String songsCountInput, String recordLabel,
                          String spotifyLink, String appleMusicLink, String imageUrl) {
        if(Boolean.TRUE.equals(isLoading.getValue())){
            return;
        }


        String safeName = "";
        if (name != null) {
            safeName = name.trim();
        }

        String safeReleaseDate = "";
        if (releaseDate != null) {
            safeReleaseDate = releaseDate.trim();
        }

        String safeGenresInput = "";
        if (genresInput != null) {
            safeGenresInput = genresInput.trim();
        }

        String safeSongsCountInput = "";
        if (songsCountInput != null) {
            safeSongsCountInput = songsCountInput.trim();
        }

        String safeRecordLabel = "";
        if (recordLabel != null) {
            safeRecordLabel = recordLabel.trim();
        }

        String safeSpotifyLink = "spotify.com";
        if (spotifyLink != null&& spotifyLink.toLowerCase().contains(safeSpotifyLink)) {
            safeSpotifyLink = spotifyLink.trim();
        }

        String safeAppleMusicLink = "music.apple.com";
        if (appleMusicLink != null&& appleMusicLink.toLowerCase().contains(safeAppleMusicLink)) {
            safeAppleMusicLink = appleMusicLink.trim();
        }

        String safeImageUrl = "";
        if (imageUrl != null) {
            safeImageUrl = imageUrl.trim();
        }

        if (safeName.isEmpty()) {
            errorMessage.setValue("Album name is required");
            return;
        }

        if (safeReleaseDate.isEmpty()) {
            errorMessage.setValue("Please select a release date");
            return;
        }

        if (safeGenresInput.isEmpty()) {
            errorMessage.setValue("Genres are required");
            return;
        }

        List<String> genreList = new ArrayList<>();
        String[] splitGenres = safeGenresInput.split(",");
        for (int i = 0; i < splitGenres.length; i++) {
            String trimmedGenre = splitGenres[i].trim();
            if (!trimmedGenre.isEmpty()) {
                genreList.add(trimmedGenre);
            }
        }

        if (genreList.isEmpty()) {
            errorMessage.setValue("Please enter at least one valid genre");
            return;
        }

        if (safeSongsCountInput.isEmpty()) {
            errorMessage.setValue("Number of songs is required");
            return;
        }

        int numberOfSongs = 0;
        try {
            numberOfSongs = Integer.parseInt(safeSongsCountInput);
        } catch (NumberFormatException e) {
            errorMessage.setValue("Invalid number of songs");
            return;
        }

        if (numberOfSongs <= 0) {
            errorMessage.setValue("Number of songs must be greater than 0");
            return;
        }

        if (safeRecordLabel.isEmpty()) {
            errorMessage.setValue("Record label is required");
            return;
        }

        if (safeSpotifyLink.isEmpty()) {
            errorMessage.setValue("Spotify link is required");
            return;
        }

        if (!Patterns.WEB_URL.matcher(safeSpotifyLink).matches()) {
            errorMessage.setValue("Please enter a valid Spotify link");
            return;
        }

        if (safeAppleMusicLink.isEmpty()) {
            errorMessage.setValue("Apple Music link is required");
            return;
        }

        if (!Patterns.WEB_URL.matcher(safeAppleMusicLink).matches()) {
            errorMessage.setValue("Please enter a valid Apple Music link");
            return;
        }

        if (safeImageUrl.isEmpty()) {
            errorMessage.setValue("Album image is required");
            return;
        }

        isLoading.setValue(true);
        errorMessage.setValue("");
        Album album = new Album(
                null,
                null,
                safeName,
                safeReleaseDate,
                genreList,
                numberOfSongs,
                safeRecordLabel,
                safeSpotifyLink,
                safeAppleMusicLink,
                safeImageUrl,
                null
        );

        repository.addAlbum(album, isSuccess,isLoading, errorMessage);
    }
}