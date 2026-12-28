package com.katza.yudbetfinalproject.callbacks;

public interface OnCountLoadedListener {
    void onSuccess(long count);
    void onError(String error);
}