package com.katza.yudbetfinalproject.models;

import java.util.List;
import java.io.Serializable;

public class Album implements Serializable {
    private List<String> genres;
    private int numberOfSongs, averageRating;
    private String appleMusicLink, imageUrl,spotifyLink,recordLabel,releaseDate,albumName,bandId,albumId,bandName;

    // Required empty constructor for Firebase Firestore
    public Album() {
        averageRating = 3;
    }

    public Album(String albumId, String bandId, String albumName, String releaseDate,
                 List<String> genres, int numberOfSongs, String recordLabel,
                 String spotifyLink, String appleMusicLink, String imageUrl,String bandName) {
        this.albumId = albumId;
        this.bandId = bandId;
        this.albumName = albumName;
        this.releaseDate = releaseDate;
        this.genres = genres;
        this.numberOfSongs = numberOfSongs;
        this.recordLabel = recordLabel;
        this.spotifyLink = spotifyLink;
        this.appleMusicLink = appleMusicLink;
        this.imageUrl = imageUrl;
        this.bandName = bandName;
        averageRating = 3;
    }

    // Getters and Setters (required by Firestore)


    public int getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(int averageRating) {
        this.averageRating = averageRating;
    }

    public String getBandName() {
        return bandName;
    }

    public void setBandName(String bandName) {
        this.bandName = bandName;
    }

    public String getAlbumId() { return albumId; }
    public void setAlbumId(String albumId) { this.albumId = albumId; }

    public String getBandId() { return bandId; }
    public void setBandId(String bandId) { this.bandId = bandId; }

    public String getAlbumName() { return albumName; }
    public void setAlbumName(String albumName) { this.albumName = albumName; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public List<String> getGenres() { return genres; }
    public void setGenres(List<String> genres) { this.genres = genres; }

    public int getNumberOfSongs() { return numberOfSongs; }
    public void setNumberOfSongs(int numberOfSongs) { this.numberOfSongs = numberOfSongs; }

    public String getRecordLabel() { return recordLabel; }
    public void setRecordLabel(String recordLabel) { this.recordLabel = recordLabel; }

    public String getSpotifyLink() { return spotifyLink; }
    public void setSpotifyLink(String spotifyLink) { this.spotifyLink = spotifyLink; }

    public String getAppleMusicLink() { return appleMusicLink; }
    public void setAppleMusicLink(String appleMusicLink) { this.appleMusicLink = appleMusicLink; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
