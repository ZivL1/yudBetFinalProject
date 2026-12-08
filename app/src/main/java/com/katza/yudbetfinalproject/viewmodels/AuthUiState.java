package com.katza.yudbetfinalproject.viewmodels;

public class AuthUiState {
    public final String statusMessage;
    public final String nextDestination; // "BAND_SETUP", or "USER_SETUP"

    public AuthUiState(String statusMessage, String nextDestination) {
        this.statusMessage = statusMessage;
        this.nextDestination = nextDestination;
    }
}
