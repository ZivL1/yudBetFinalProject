package com.katza.yudbetfinalproject.repositories;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.katza.yudbetfinalproject.callbacks.AuthCallBack;


public class AuthRepository {

    private static AuthRepository instance;
    private final FirebaseAuth mAuth;

    private AuthRepository() {
        mAuth = FirebaseAuth.getInstance();
    }

    public static synchronized AuthRepository getInstance() {
        if (instance == null) {
            instance = new AuthRepository();
        }
        return instance;
    }


    public boolean isUserLoggedIn() {
        return mAuth.getCurrentUser() != null;
    }

    public void login(String email, String password, AuthCallBack callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult authResult) {
                        callback.onSuccess();
                    }
                })
                .addOnFailureListener(e -> callback.onError("Email or password are incorrect"));
    }

    public void register(String email, String password, AuthCallBack callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult authResult) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            callback.onSuccess();
                        } else {
                            callback.onError("Error creating a new account");
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.d("AUTH_ERROR", e.toString());
                        callback.onError("Error creating a new account");
                    }
                });
    }
}