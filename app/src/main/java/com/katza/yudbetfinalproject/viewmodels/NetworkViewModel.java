package com.katza.yudbetfinalproject.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.katza.yudbetfinalproject.repositories.NetworkRepository;

public class NetworkViewModel extends AndroidViewModel {
    private final NetworkRepository repository;

    public NetworkViewModel(@NonNull Application application) {
        super(application);
        repository = new NetworkRepository(application);
        repository.startMonitoring();
    }
    public LiveData<Boolean> getIsConnected(){
        return repository.getIsConnected();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        repository.stopMonitoring();
    }
    public boolean isNetworkAvailable() {
        return repository.checkCurrentConnection();
    }
}
