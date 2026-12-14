package com.katza.yudbetfinalproject;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.katza.yudbetfinalproject.utils.ImageUtils;
import com.katza.yudbetfinalproject.viewmodels.AddAlbumViewModel;

import java.io.IOException;

public class addAlbumActivity extends AppCompatActivity {

    private ImageView ivAlbumCover;
    private TextView tvUploadImage;
    private DatePicker dpReleaseDate;
    private EditText etSpotifyLink,etAppleMusicLink,etRecordLabel,etNumberOfSongs,etGenres,etAlbumName;
    private Button btnSaveAlbum;
    private AddAlbumViewModel viewModel;
    private String encodedImageBase64 = "";
    ProgressBar progressBar;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    try {
                        Bitmap bitmap = ImageUtils.convertUriToBitmap(this, uri);
                        if (bitmap != null) {
                            ivAlbumCover.setPadding(0, 0, 0, 0);
                            ivAlbumCover.setImageTintList(null);
                            ivAlbumCover.setImageBitmap(bitmap);

                            String base64 = ImageUtils.convertBitmapToBase64(bitmap);
                            if (base64 != null) encodedImageBase64 = base64;
                            else encodedImageBase64 = "";
                        }
                    } catch (IOException e) {
                        Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_album);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(AddAlbumViewModel.class);

        initViews();
        initListeners();
        observeViewModel();
    }

    private void initViews() {
        ivAlbumCover = findViewById(R.id.ivAlbumCover);
        tvUploadImage = findViewById(R.id.tvUploadImage);
        etAlbumName = findViewById(R.id.etAlbumName);
        dpReleaseDate = findViewById(R.id.dpReleaseDate);
        etGenres = findViewById(R.id.etGenres);
        etNumberOfSongs = findViewById(R.id.etNumberOfSongs);
        etRecordLabel = findViewById(R.id.etRecordLabel);
        etSpotifyLink = findViewById(R.id.etSpotifyLink);
        etAppleMusicLink = findViewById(R.id.etAppleMusicLink);
        btnSaveAlbum = findViewById(R.id.btnSaveAlbum);
        progressBar = findViewById(R.id.progressBarAdd);
    }

    private void initListeners() {
        tvUploadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickImageLauncher.launch("image/*");
            }
        });
        ivAlbumCover.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickImageLauncher.launch("image/*");
            }
        });

        btnSaveAlbum.setOnClickListener(v -> {
            int day = dpReleaseDate.getDayOfMonth();
            int month = dpReleaseDate.getMonth() + 1; // 0-indexed (0 = Jan)
            int year = dpReleaseDate.getYear();
            String releaseDate = day + "/" + month + "/" + year;

            viewModel.saveAlbum(
                    etAlbumName.getText().toString(),
                    releaseDate,
                    etGenres.getText().toString(),
                    etNumberOfSongs.getText().toString(),
                    etRecordLabel.getText().toString(),
                    etSpotifyLink.getText().toString(),
                    etAppleMusicLink.getText().toString(),
                    encodedImageBase64
            );
        });
    }

    private void observeViewModel() {
        viewModel.getIsSuccess().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                if (Boolean.TRUE.equals(success)) {
                    Toast.makeText(addAlbumActivity.this, "Album added successfully!", Toast.LENGTH_SHORT).show();
                    addAlbumActivity.this.finish();
                }
            }
        });
        viewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String error) {
                if (error != null && !error.isEmpty()) {
                    Toast.makeText(addAlbumActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            }
        });
        viewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                if(Boolean.TRUE.equals(aBoolean)){
                    progressBar.setVisibility(View.VISIBLE);
                }else{
                    progressBar.setVisibility(View.GONE);
                }
            }
        });
    }
}