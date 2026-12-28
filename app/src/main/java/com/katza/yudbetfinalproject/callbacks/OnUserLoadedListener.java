package com.katza.yudbetfinalproject.callbacks;

import com.google.firebase.firestore.DocumentSnapshot;

public interface OnUserLoadedListener {
    void onSuccess(DocumentSnapshot documentSnapshot);
    void onError(String error);
}