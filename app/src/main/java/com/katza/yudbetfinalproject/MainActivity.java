package com.katza.yudbetfinalproject;

import static android.view.View.VISIBLE;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.katza.yudbetfinalproject.adapters.AlbumAdapter;
import com.katza.yudbetfinalproject.callbacks.OnAlbumClickListener;
import com.katza.yudbetfinalproject.models.Album;
import com.katza.yudbetfinalproject.viewmodels.LoadAlbumViewModel;

import java.util.List;

public class MainActivity extends BaseActivity {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    String USER_COLLECTION_NAME = "users";
    Button btnAddAlbum;
    NavigationBarView navBar;
    RecyclerView rvAlbums;
    AlbumAdapter albumAdapter;
    LoadAlbumViewModel albumViewModel;
    ProgressBar progressBar;
    EditText searchBar;
    TextView btnToggleFilter;

    @Override  
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initviews();
        setupRecyclerView();
        setupViewModel();
        initListeners();


    }

    private void setupViewModel() {
        albumViewModel = new ViewModelProvider(this).get(LoadAlbumViewModel.class);
        albumViewModel.getAlbums().observe(this, new Observer<List<Album>>() {
            @Override
            public void onChanged(List<Album> albums) {
                albumAdapter.setAlbums(albums);
            }
        });
        albumViewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                if (Boolean.TRUE.equals(aBoolean)) {
                    progressBar.setVisibility(View.VISIBLE);
                    navBar.setEnabled(false);
                    btnAddAlbum.setEnabled(false);
                    btnToggleFilter.setEnabled(false);
                } else {
                    progressBar.setVisibility(View.GONE);
                    navBar.setEnabled(true);
                    btnAddAlbum.setEnabled(true);
                    btnToggleFilter.setEnabled(true);
                }
            }
        });
        albumViewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String error) {
                if (error != null && !error.isEmpty()) {
                    Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void setupRecyclerView() {
        rvAlbums.setLayoutManager(new LinearLayoutManager(this));
        albumAdapter = new AlbumAdapter(new OnAlbumClickListener() {
            @Override
            public void onAlbumClick(Album album) {
                Intent intent = new Intent(MainActivity.this, ViewAlbumActivity.class);
                intent.putExtra("ALBUM_DATA", album);
                startActivity(intent);
            }
        });
        rvAlbums.setAdapter(albumAdapter);
    }

    private void initListeners() {
        navBar.setSelectedItemId(R.id.nav_home);
        navBar.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if(id== R.id.nav_home){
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
                    //move to profile
                    startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                    return true;
                }
                return false;
            }
        });

        btnAddAlbum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, addAlbumActivity.class));
                //startActivity(new Intent(MainActivity.this, ViewAlbumActivity.class));
            }
        });
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                albumViewModel.searchAlbums(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        btnToggleFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showFilterMenu(view);
            }
        });
    }

    private void showFilterMenu(View anchor) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.popup_star_filter,null);

        PopupWindow popupWindow = new PopupWindow(popupView, ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT,true);
        popupView.findViewById(R.id.optAll).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                albumViewModel.filterByRating(null);
                popupWindow.dismiss();
            }
        });
        popupView.findViewById(R.id.opt1Stars).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                albumViewModel.filterByRating(1);
                popupWindow.dismiss();
            }
        });
        popupView.findViewById(R.id.opt2Stars).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                albumViewModel.filterByRating(2);
                popupWindow.dismiss();
            }
        });
        popupView.findViewById(R.id.opt3Stars).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                albumViewModel.filterByRating(3);
                popupWindow.dismiss();
            }
        });
        popupView.findViewById(R.id.opt4Stars).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                albumViewModel.filterByRating(4);
                popupWindow.dismiss();
            }
        });
        popupView.findViewById(R.id.opt5Stars).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                albumViewModel.filterByRating(5);
                popupWindow.dismiss();
            }
        });
        popupView.findViewById(R.id.opt0Stars).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                albumViewModel.filterByRating(0);
                popupWindow.dismiss();
            }
        });
        popupWindow.showAsDropDown(anchor, 0, 8);
    }

    private void initviews() {
        navBar = findViewById(R.id.bottom_navigation);
        btnAddAlbum = findViewById(R.id.btnAddAlbum);
        rvAlbums = findViewById(R.id.rvAlbums);
        progressBar = findViewById(R.id.progressBarMain);
        searchBar = findViewById(R.id.etSearch);
        btnToggleFilter = findViewById(R.id.btnToggleFilter);
    }

    @Override
    protected void onStart() {
        super.onStart();
        checkRegister();
        if (albumViewModel != null) {
            albumViewModel.loadAlbums(); // Refreshes the list when returning from addAlbumActivity
        }
    }

    private void checkRegister() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser == null){
            Intent intent = new Intent(MainActivity.this, UserAuthActivity.class);
            startActivity(intent);
            finish();
            return;

        }

        if (!isNetworkAvailable()) {
            return;
        }

        String uid = currentUser.getUid();
        db.collection(USER_COLLECTION_NAME) // or "users"
                .document(uid)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if (!documentSnapshot.exists()) {
                            startActivity(new Intent(MainActivity.this, UserAuthNextActivity.class));
                            finish();
                            return;
                        }
                        if (documentSnapshot.getBoolean("isBand")){
                            btnAddAlbum.setVisibility(VISIBLE);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(MainActivity.this, "Failed to check user data", Toast.LENGTH_SHORT).show();
                    }
                });

    }
}