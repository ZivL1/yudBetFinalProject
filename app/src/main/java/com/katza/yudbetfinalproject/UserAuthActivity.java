package com.katza.yudbetfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.katza.yudbetfinalproject.viewmodels.AuthUiState;
import com.katza.yudbetfinalproject.viewmodels.AuthViewModel;

import kotlin.TuplesKt;

public class UserAuthActivity extends AppCompatActivity {

    Button btnRegister, btnSignIn;
    TextView tvUserAuthStatus, tvToArtistAuth;
    EditText etEmail, etPass;
    private AuthViewModel viewModel;
    ProgressBar progressBar;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_auth);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initViews();
        initListeners();
        observeViewModel();


    }

    private void observeViewModel() {
        viewModel.getUiState().observe(this, new Observer<AuthUiState>() {
            @Override
            public void onChanged(AuthUiState state) {
                if (state.statusMessage != null) tvUserAuthStatus.setText(state.statusMessage);
                else tvUserAuthStatus.setText("");

                if ("MAIN".equals(state.nextDestination)) {
                    startActivity(new Intent(UserAuthActivity.this, MainActivity.class));
                    finish();
                } else if ("USER_NEXT".equals(state.nextDestination)) {
                    startActivity(new Intent(UserAuthActivity.this, UserAuthNextActivity.class));
                    finish();
                }
            }
        });
        viewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                boolean isLoading = Boolean.TRUE.equals(aBoolean);
                btnRegister.setEnabled(!isLoading);
                btnSignIn.setEnabled(!isLoading);
                tvToArtistAuth.setEnabled(!isLoading);
                if (isLoading){
                    progressBar.setVisibility(View.VISIBLE);
                }else{
                    progressBar.setVisibility(View.GONE);
                }
            }
        });
    }

    private void initListeners() {
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = etEmail.getText().toString().trim();
                String password = etPass.getText().toString();
                viewModel.signUp(email,password);
            }
        });

        btnSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = etEmail.getText().toString().trim();
                String password = etPass.getText().toString();
                viewModel.signIn(email,password);
            }
        });
        tvToArtistAuth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(UserAuthActivity.this, BandAuthActivity.class));
                finish();
            }
        });
    }

    private void initViews() {
        btnRegister = findViewById(R.id.btnRegisterUser);
        btnSignIn = findViewById(R.id.btnSignInUser);
        tvUserAuthStatus = findViewById(R.id.tvAuthUserStatus);
        tvToArtistAuth = findViewById(R.id.tvToArtistAuth);
        etEmail = findViewById(R.id.etEmailAuthUser);
        etPass = findViewById(R.id.etPassAuthUser);
        progressBar = findViewById(R.id.progressBarUserAuth);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
    }

    @Override
    protected void onStart() {
        super.onStart();
        viewModel.checkCurrentUser();
    }


}