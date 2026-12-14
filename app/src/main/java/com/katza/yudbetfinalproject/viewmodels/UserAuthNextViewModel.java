package com.katza.yudbetfinalproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.yudbetfinalproject.callbacks.SaveCallback;
import com.katza.yudbetfinalproject.repositories.AuthProfileRepository;

import java.util.HashMap;
import java.util.Map;

public class UserAuthNextViewModel extends ViewModel {

    private final AuthProfileRepository repository = AuthProfileRepository.getInstance();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getSaveSuccess() {
        return saveSuccess;
    }
    public LiveData<Boolean> getIsLoading(){return isLoading;}

    public void submitUserInfo(String fullName, String username, int day, int month, int year) {
        if(Boolean.TRUE.equals(isLoading.getValue())) {
            return;
        }

        String trimmedName = fullName != null ? fullName.trim() : "";
        String trimmedUsername = username != null ? username.trim() : "";

        if (trimmedName.isEmpty() || trimmedUsername.isEmpty()) {
            errorMessage.setValue("at least one field is empty");
            return;
        }

        errorMessage.setValue("");
        isLoading.setValue(true);

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("username", trimmedUsername);
        userMap.put("fullname", trimmedName);
        userMap.put("birthday", day);
        userMap.put("birthmonth", month);
        userMap.put("birthyear", year);
        userMap.put("isBand", false);

        repository.saveUserProfile(userMap, new SaveCallback() {
            @Override
            public void onSuccess() {
                saveSuccess.postValue(true);
                isLoading.setValue(false);

            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.setValue(false);
            }
        });
    }
}