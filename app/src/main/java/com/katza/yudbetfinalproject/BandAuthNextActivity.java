package com.katza.yudbetfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.katza.yudbetfinalproject.viewmodels.BandAuthNextViewModel;

public class BandAuthNextActivity extends AppCompatActivity {

    private Button btnFinishBandAuth;
    private EditText etLink, etAbout, etRecord, etCountry, etGenre, etNumOfAlbums, etFormationyear, etBandName;
    private BandAuthNextViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_band_auth_next);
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
        btnFinishBandAuth = findViewById(R.id.btnFinishBandAuth);
        etLink = findViewById(R.id.etLink);
        etAbout = findViewById(R.id.etAbout);
        etRecord = findViewById(R.id.etRecordLabel);
        etCountry = findViewById(R.id.etCountry);
        etGenre = findViewById(R.id.etGenre);
        etNumOfAlbums = findViewById(R.id.etNumOfAlbums);
        etFormationyear = findViewById(R.id.etFormationyear);
        etBandName = findViewById(R.id.etBandName);

        viewModel = new ViewModelProvider(this).get(BandAuthNextViewModel.class);
    }

    private void initListeners() {
        btnFinishBandAuth.setOnClickListener(view -> viewModel.submitBandInfo(
                etLink.getText().toString(),
                etAbout.getText().toString(),
                etRecord.getText().toString(),
                etCountry.getText().toString(),
                etGenre.getText().toString(),
                etNumOfAlbums.getText().toString(),
                etFormationyear.getText().toString(),
                etBandName.getText().toString()
        ));
    }

    private void observeViewModel() {
        viewModel.getErrorMessage().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getSaveSuccess().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(BandAuthNextActivity.this, MainActivity.class));
                finish();
            }
        });
    }
}