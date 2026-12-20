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
import androidx.core.view.WindowCompat;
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

public class BandAuthActivity extends AppCompatActivity {

    Button btnRegister, btnSignIn;
    TextView tvArtistAuthStatus, tvToUserAuth;
    EditText etEmail, etPass;
    private AuthViewModel viewModel;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_band_auth);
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
                if (state.statusMessage != null) tvArtistAuthStatus.setText(state.statusMessage);
                else tvArtistAuthStatus.setText("");

                if ("MAIN".equals(state.nextDestination)) {
                    BandAuthActivity.this.startActivity(new Intent(BandAuthActivity.this, MainActivity.class));
                    BandAuthActivity.this.finish();
                } else if ("BAND_NEXT".equals(state.nextDestination)) {
                    BandAuthActivity.this.startActivity(new Intent(BandAuthActivity.this, BandAuthNextActivity.class));
                    BandAuthActivity.this.finish();
                }
            }
        });
        viewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                boolean isLoading = Boolean.TRUE.equals(aBoolean);
                btnRegister.setEnabled(!isLoading);
                btnSignIn.setEnabled(!isLoading);
                tvToUserAuth.setEnabled(!isLoading);
                if(isLoading){
                    progressBar.setVisibility(View.VISIBLE);
                }else{
                    progressBar.setVisibility(View.GONE);
                }
            }
        });

    }


    private void initListeners() {
        tvToUserAuth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(BandAuthActivity.this, UserAuthActivity.class));
                finish();
            }
        });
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
    }

    private void initViews() {
        btnRegister = findViewById(R.id.btnRegisterBand);
        btnSignIn = findViewById(R.id.btnSignInBand);
        tvArtistAuthStatus = findViewById(R.id.tvAuthBandStatus);
        tvToUserAuth = findViewById(R.id.tvToUserAuth);
        etEmail = findViewById(R.id.etEmailAuthBand);
        etPass = findViewById(R.id.etPassAuthBand);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        viewModel.setAccountType("BAND");
        progressBar = findViewById(R.id.progressBarBandAuth);
    }


}