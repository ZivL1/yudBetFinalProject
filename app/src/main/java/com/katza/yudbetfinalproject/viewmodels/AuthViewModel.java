package com.katza.yudbetfinalproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.katza.yudbetfinalproject.repositories.AuthRepository;
import com.katza.yudbetfinalproject.callbacks.AuthCallBack;

public class AuthViewModel extends ViewModel {

    // Uses the single shared AuthRepository instance
    private final AuthRepository repository = AuthRepository.getInstance();

    private final MutableLiveData<AuthUiState> uiState = new MutableLiveData<>(new AuthUiState("", null));
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    private String accountType = "USER";

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public LiveData<AuthUiState> getUiState() {
        return uiState;
    }
    public LiveData<Boolean> getIsLoading(){return isLoading;}

    public void checkCurrentUser() {
        if (repository.isUserLoggedIn()) {
            uiState.setValue(new AuthUiState("", "MAIN"));
        }
    }

    public void signIn(String email, String password) {
        if(Boolean.TRUE.equals(isLoading.getValue())){
            return;
        }

        if (email.isEmpty() || password.isEmpty()) {
            uiState.setValue(new AuthUiState("At least one of the fields is empty", null));
            return;
        }

        uiState.setValue(new AuthUiState("", null));
        isLoading.setValue(true);

        repository.login(email, password, new AuthCallBack() {
            @Override
            public void onSuccess() {
                uiState.postValue(new AuthUiState("", "MAIN"));
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                uiState.postValue(new AuthUiState(message, null));
                isLoading.setValue(false);
            }
        });
    }

    public void signUp(String email, String password) {
        if(Boolean.TRUE.equals(isLoading.getValue())){
            return;
        }
        if (email.isEmpty() || password.isEmpty()) {
            uiState.setValue(new AuthUiState("At least one of the fields is empty", null));
            return;
        }
        if (password.length() < 8) {
            uiState.setValue(new AuthUiState("Password must be at least 8 characters long", null));
            return;
        }

        uiState.setValue(new AuthUiState("", null));
        isLoading.setValue(true);

        repository.register(email, password, new AuthCallBack() {
            @Override
            public void onSuccess() {
                String destination;
                if ("BAND".equals(accountType)) destination = "BAND_NEXT";
                else destination = "USER_NEXT";
                uiState.postValue(new AuthUiState("", destination));
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                uiState.postValue(new AuthUiState(message, null));
                isLoading.setValue(false);
            }
        });
    }
}