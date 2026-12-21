package com.katza.yudbetfinalproject.repositories;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.katza.yudbetfinalproject.callbacks.OnConnectionChangeListener;

public class NetworkRepository {

    private final ConnectivityManager connectivityManager;
    private final MutableLiveData<Boolean> isConnected = new MutableLiveData<>();
    private final ConnectivityManager.NetworkCallback networkCallback;
    private boolean isRegistered = false;

    public NetworkRepository(Context context) {
        this(context, null);
    }

    public NetworkRepository(Context context, OnConnectionChangeListener listener) {
        connectivityManager = (ConnectivityManager)
                context.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);

        isConnected.setValue(checkCurrentConnection());

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                isConnected.postValue(true);
                if (listener != null) {
                    listener.onConnectionAvailable();
                }
            }

            @Override
            public void onLost(@NonNull Network network) {
                isConnected.postValue(checkCurrentConnection());
                if (listener != null) {
                    listener.onConnectionLost();
                }
            }
        };
    }

    public LiveData<Boolean> getIsConnected() {
        return isConnected;
    }

    public void startMonitoring() {
        if (connectivityManager == null || isRegistered) return;

        isConnected.setValue(checkCurrentConnection());
        NetworkRequest request = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();
        connectivityManager.registerNetworkCallback(request, networkCallback);
        isRegistered = true;
    }

    public void stopMonitoring() {
        if (connectivityManager == null || !isRegistered) return;

        try {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        } catch (IllegalArgumentException ignored) {
            // Already unregistered
        }
        isRegistered = false;
    }

    public boolean checkCurrentConnection() {
        if (connectivityManager == null) return false;

        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) return false;

        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}