package com.katza.yudbetfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.katza.yudbetfinalproject.viewmodels.UserAuthNextViewModel;

public class UserAuthNextActivity extends AppCompatActivity {

    private Button btnFinishUserAuth;
    private EditText etUsername, etFullName;
    private DatePicker dpBirthDate;
    private UserAuthNextViewModel viewModel;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_auth_next);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        initListeners();
        observeViewModel();
    }

    private void initViews() {
        btnFinishUserAuth = findViewById(R.id.btnFinishUserAuth);
        etUsername = findViewById(R.id.etUsername);
        etFullName = findViewById(R.id.etFullName);
        dpBirthDate = findViewById(R.id.dpBirthDate);
        progressBar = findViewById(R.id.progressBarUserAuthNext);

        viewModel = new ViewModelProvider(this).get(UserAuthNextViewModel.class);
    }

    private void initListeners() {
        btnFinishUserAuth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String username = etUsername.getText().toString();
                String fullName = etFullName.getText().toString();
                int day = dpBirthDate.getDayOfMonth();
                int month = dpBirthDate.getMonth() + 1;
                int year = dpBirthDate.getYear();

                viewModel.submitUserInfo(fullName, username, day, month, year);
            }
        });
    }

    private void observeViewModel() {
        viewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String msg) {
                if (msg != null && !msg.isEmpty()) {
                    Toast.makeText(UserAuthNextActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }
        });

        viewModel.getSaveSuccess().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                if (Boolean.TRUE.equals(success)) {
                    Toast.makeText(UserAuthNextActivity.this, "Account created successfully", Toast.LENGTH_SHORT).show();
                    UserAuthNextActivity.this.startActivity(new Intent(UserAuthNextActivity.this, MainActivity.class));
                    UserAuthNextActivity.this.finish();
                }
            }
        });
        viewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                boolean isLoading = Boolean.TRUE.equals(aBoolean);
                btnFinishUserAuth.setEnabled(!isLoading);
                if (isLoading){
                    progressBar.setVisibility(View.VISIBLE);
                }else{
                    progressBar.setVisibility(View.GONE);
                }
            }
        });
    }
}