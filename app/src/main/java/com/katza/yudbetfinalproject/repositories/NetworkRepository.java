package com.katza.yudbetfinalproject.repositories;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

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
                notifyConnectionState(checkCurrentConnection(), listener);
            }

            @Override
            public void onLost(@NonNull Network network) {
                notifyConnectionState(checkCurrentConnection(), listener);
            }

            @Override
            public void onCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities caps) {
                boolean hasInternet =
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                notifyConnectionState(hasInternet, listener);
            }
        };
    }

    private void notifyConnectionState(boolean connected, OnConnectionChangeListener listener) {
        isConnected.postValue(connected);
        if (listener != null) {
            if (connected) {
                listener.onConnectionAvailable();
            } else {
                listener.onConnectionLost();
            }
        }
    }

    public LiveData<Boolean> getIsConnected() {
        return isConnected;
    }

    public void startMonitoring() {
        if (connectivityManager == null || isRegistered) return;

        isConnected.setValue(checkCurrentConnection());
        // Tracks whichever network Android is currently routing traffic through
        connectivityManager.registerDefaultNetworkCallback(networkCallback);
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
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }
}