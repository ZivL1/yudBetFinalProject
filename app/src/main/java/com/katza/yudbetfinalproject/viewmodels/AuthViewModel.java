package com.katza.yudbetfinalproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.katza.yudbetfinalproject.repositories.AuthRepository;
import com.katza.yudbetfinalproject.callbacks.AuthCallBack;

public class AuthViewModel extends ViewModel {

    // Uses the single shared AuthRepository instance
    private final AuthRepository repository = AuthRepository.getInstance();

    private final MutableLiveData<AuthUiState> uiState =
            new MutableLiveData<>(new AuthUiState("", null));

    private String accountType = "USER";

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public LiveData<AuthUiState> getUiState() {
        return uiState;
    }

    public void checkCurrentUser() {
        if (repository.isUserLoggedIn()) {
            uiState.setValue(new AuthUiState("", "MAIN"));
        }
    }

    public void signIn(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            uiState.setValue(new AuthUiState("At least one of the fields is empty", null));
            return;
        }

        uiState.setValue(new AuthUiState("", null));

        repository.login(email, password, new AuthCallBack() {
            @Override
            public void onSuccess() {
                uiState.postValue(new AuthUiState("", "MAIN"));
            }

            @Override
            public void onError(String message) {
                uiState.postValue(new AuthUiState(message, null));
            }
        });
    }

    public void signUp(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            uiState.setValue(new AuthUiState("At least one of the fields is empty", null));
            return;
        }
        if (password.length() < 8) {
            uiState.setValue(new AuthUiState("Password must be at least 8 characters long", null));
            return;
        }

        uiState.setValue(new AuthUiState("", null));

        repository.register(email, password, new AuthCallBack() {
            @Override
            public void onSuccess() {
                String destination = "BAND".equals(accountType) ? "BAND_NEXT" : "USER_NEXT";
                uiState.postValue(new AuthUiState("", destination));
            }

            @Override
            public void onError(String message) {
                uiState.postValue(new AuthUiState(message, null));
            }
        });
    }
}