package com.katza.yudbetfinalproject;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.appcompat.app.AlertDialog;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.katza.yudbetfinalproject.utils.ImageUtils;
import com.katza.yudbetfinalproject.viewmodels.ProfileViewModel;

import java.io.IOException;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    TextView tvUserName,tvFavoriteAlbumsCount, tvFollowsCount;
    Button btnUploadImage, btnLogout, btnDeleteAccount;
    NavigationBarView navBar;
    private String encodedImageBase64 = "";
    ImageView ivProfileImage;
    private ProfileViewModel profileViewModel;
    private ProgressBar progressBar;
    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    launchCameraSafely();
                } else {
                    Toast.makeText(this, "Camera permission is required to take a photo", Toast.LENGTH_SHORT).show();
                }
            });
    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    try {
                        Bitmap bitmap = ImageUtils.convertUriToBitmap(this, uri);
                        if (bitmap != null) {
                            ivProfileImage.setPadding(0, 0, 0, 0);
                            ivProfileImage.setImageTintList(null);
                            ivProfileImage.setImageBitmap(bitmap);

                            String base64 = ImageUtils.convertBitmapToBase64(bitmap);
                            if (base64 != null) {
                                encodedImageBase64 = base64;
                                saveProfileImageToFirestore(encodedImageBase64);
                            }
                            else encodedImageBase64 = "";
                        }
                    } catch (IOException e) {
                        Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            });
    private final ActivityResultLauncher<Void> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    ivProfileImage.setPadding(0, 0, 0, 0);
                    ivProfileImage.setImageTintList(null);
                    ivProfileImage.setImageBitmap(bitmap);

                    String base64 = ImageUtils.convertBitmapToBase64(bitmap);
                    if (base64 != null) {
                        encodedImageBase64 = base64;
                        // Save to Firestore here if you want it saved immediately
                        saveProfileImageToFirestore(encodedImageBase64);
                    } else {
                        encodedImageBase64 = "";
                        Toast.makeText(this, "Failed to compress image", Toast.LENGTH_SHORT).show();
                    }
                }
            });


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initviews();

        if(mAuth.getCurrentUser()!=null){
            populateProfileData();
            setupListeners();
        }else{
            Toast.makeText(this, "error user not logged in", Toast.LENGTH_SHORT).show();
        }

    }

    private void setupListeners() {
        //tvFavoriteAlbumsCount
        //tvFollowsCount
        btnUploadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PopupMenu popupMenu = new PopupMenu(ProfileActivity.this, view);
                popupMenu.getMenuInflater().inflate(R.menu.camera_or_gallery_menu, popupMenu.getMenu());

                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        int id = item.getItemId();
                        if (id == R.id.option_camera) {
                            if (androidx.core.content.ContextCompat.checkSelfPermission(
                                    ProfileActivity.this, android.Manifest.permission.CAMERA)
                                    == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                launchCameraSafely();
                            } else {
                                requestCameraPermissionLauncher.launch(android.Manifest.permission.CAMERA);
                            }
                            return true;
                        } else if (id == R.id.option_gallery) {
                            pickImageLauncher.launch("image/*");
                            return true;
                        }
                        return false;
                    }
                });

                popupMenu.show();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mAuth.signOut();
                Intent intent = new Intent(ProfileActivity.this, UserAuthActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);//wipes all screens before
                startActivity(intent);
                finish();
            }
        });
        btnDeleteAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new AlertDialog.Builder(ProfileActivity.this)
                        .setTitle("Delete Account")
                        .setMessage("Are you sure you want to permanently delete your account? This action cannot be undone.")
                        .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Trigger your delete logic here
                                deleteUserAccount();
                            }
                        })
                        .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        })
                        .show();
            }
        });
        navBar.setSelectedItemId(R.id.nav_profile);
        navBar.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if(id== R.id.nav_home){
                    //move home
                    startActivity(new Intent(ProfileActivity.this, MainActivity.class));
                    return true;
                }
                if(id==R.id.nav_ai){
                    //move to ai
                    return true;
                }
                if(id==R.id.nav_friends){
                    //move to friends
                    return true;
                }
                if(id == R.id.nav_profile){
                    return true;
                }
                return false;
            }
        });

    }

    private void deleteUserAccount() {profileViewModel.deleteUserAccount(mAuth.getCurrentUser());}
    private void launchCameraSafely() {
        try {
            takePictureLauncher.launch(null);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open camera", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveProfileImageToFirestore(String base64Image) {
        if (mAuth.getCurrentUser() == null || base64Image.isEmpty()) return;

        String uid = mAuth.getCurrentUser().getUid();
        db.collection("users")
                .document(uid)
                .update("profileImage", base64Image)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(ProfileActivity.this, "Profile photo updated!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(ProfileActivity.this, "Failed to save photo", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void populateProfileData() {
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        String uid = mAuth.getCurrentUser().getUid();

        // Observe loading state
        profileViewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean loading) {
                boolean busy = Boolean.TRUE.equals(loading);
                if (busy) progressBar.setVisibility(View.VISIBLE);
                else progressBar.setVisibility(View.GONE);
                btnUploadImage.setEnabled(!busy);
                btnLogout.setEnabled(!busy);
                btnDeleteAccount.setEnabled(!busy);
            }
        });

        // Observe profile fields
        profileViewModel.getUsername().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String name) {
                tvUserName.setText(name);
            }
        });

        profileViewModel.getFollowsCount().observe(this, new Observer<Long>() {
            @Override
            public void onChanged(Long count) {
                tvFollowsCount.setText(String.valueOf(count));
            }
        });

        profileViewModel.getFavoriteAlbumsCount().observe(this, new Observer<Long>() {
            @Override
            public void onChanged(Long count) {
                tvFavoriteAlbumsCount.setText(String.valueOf(count));
            }
        });

        profileViewModel.getProfileImageBase64().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String base64) {
                if (base64 != null && !base64.isEmpty()) {
                    Bitmap bitmap = ImageUtils.convertBase64ToBitmap(base64);
                    if (bitmap != null) {
                        ivProfileImage.setPadding(0, 0, 0, 0);
                        ivProfileImage.setImageTintList(null);
                        ivProfileImage.setImageBitmap(bitmap);
                    }
                }
            }
        });

        // Observe messages
        profileViewModel.getStatusMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String msg) {
                Toast.makeText(ProfileActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
        });

        profileViewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String err) {
                Toast.makeText(ProfileActivity.this, err, Toast.LENGTH_SHORT).show();
            }
        });
        profileViewModel.getAccountDeleted().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean deleted) {
                if (Boolean.TRUE.equals(deleted)) {
                    Toast.makeText(ProfileActivity.this, "Account deleted", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ProfileActivity.this, UserAuthActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    ProfileActivity.this.startActivity(intent);
                    ProfileActivity.this.finish();
                }
            }
        });

        // Start loading data from Firestore
        profileViewModel.loadProfileData(uid);
    }

    private void initviews() {
        tvUserName = findViewById(R.id.tvUsername);
        tvFavoriteAlbumsCount = findViewById(R.id.tvFavoriteAlbumsCount);
        tvFollowsCount = findViewById(R.id.tvFollowsCount);
        btnUploadImage = findViewById(R.id.btnUploadImage);
        btnLogout = findViewById(R.id.btnLogout);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);
        navBar = findViewById(R.id.bottom_navigation);
        ivProfileImage = findViewById(R.id.ivProfileImage);
        progressBar = findViewById(R.id.progressBarProfile);
    }
}