package com.katza.yudbetfinalproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.yudbetfinalproject.callbacks.SaveCallback;
import com.katza.yudbetfinalproject.repositories.AuthProfileRepository;

import java.util.HashMap;
import java.util.Map;

public class BandAuthNextViewModel extends ViewModel {

    private final AuthProfileRepository repository = AuthProfileRepository.getInstance();

    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>(false);
    private  final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getSaveSuccess() {
        return saveSuccess;
    }
    public LiveData<Boolean> getIsLoading(){return isLoading;}

    public void submitBandInfo(String link, String about, String record, String country,
                               String genre, String numOfAlbums, String formationYear, String bandName) {
        if(Boolean.TRUE.equals(isLoading.getValue())){
            return;
        }

        String tLink = link != null ? link.trim() : "";
        String tAbout = about != null ? about.trim() : "";
        String tRecord = record != null ? record.trim() : "";
        String tCountry = country != null ? country.trim() : "";
        String tGenre = genre != null ? genre.trim() : "";
        String tAlbums = numOfAlbums != null ? numOfAlbums.trim() : "";
        String tYear = formationYear != null ? formationYear.trim() : "";
        String tBandName = bandName != null ? bandName.trim() : "";

        if (tLink.isEmpty() || tAbout.isEmpty() || tRecord.isEmpty() || tCountry.isEmpty()
                || tGenre.isEmpty() || tAlbums.isEmpty() || tYear.isEmpty() || tBandName.isEmpty()) {
            errorMessage.setValue("at least one field is empty");
            return;
        }

        isLoading.setValue(true);
        errorMessage.setValue("");

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("link", tLink);
        userMap.put("about", tAbout);
        userMap.put("record", tRecord);
        userMap.put("country", tCountry);
        userMap.put("genre", tGenre);
        userMap.put("numOfAlbums", tAlbums);
        userMap.put("formationYear", tYear);
        userMap.put("bandName", tBandName);
        userMap.put("isBand", true);

        repository.saveUserProfile(userMap, new SaveCallback() {
            @Override
            public void onSuccess() {
                saveSuccess.postValue(true);
                isLoading.setValue(false);
                errorMessage.setValue("");
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.setValue(false);
            }
        });
    }
}