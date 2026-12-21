package com.katza.yudbetfinalproject;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.katza.yudbetfinalproject.adapters.CommentAdapter;
import com.katza.yudbetfinalproject.callbacks.OnCommentDeleteListener;
import com.katza.yudbetfinalproject.models.Album;
import com.katza.yudbetfinalproject.models.Comment;
import com.katza.yudbetfinalproject.utils.ImageUtils;
import com.katza.yudbetfinalproject.viewmodels.CommentViewModel;
import com.katza.yudbetfinalproject.viewmodels.LikeViewModel;
import com.katza.yudbetfinalproject.viewmodels.ReminderViewModel;

import java.util.Calendar;
import java.util.List;

public class ViewAlbumActivity extends BaseActivity {

    private Album currentAlbum;
    private ImageView ivAlbumCover;
    private TextView tvAlbumName, tvBandName, tvReleaseDate, tvNumberOfSongs, tvRecordLabel, tvGenres;
    private ImageButton btnBack, btnAppleMusic, btnSpotify, btnAddToLike, btnAddReminder;
    private ReminderViewModel reminderViewModel;

    // Comment UI & MVVM components
    private RatingBar rbUserRating;
    private EditText etCommentInput;
    private Button btnPostComment;
    private RecyclerView rvComments;
    private CommentAdapter commentAdapter;
    private CommentViewModel commentViewModel;
    private ProgressBar progressBar;
    private LikeViewModel likeViewModel;


    // Firebase Auth & Firestore (to get current user's ID and username)
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String currentUserId = "";
    private String currentUserName = "Anonymous";
    private String COLLECTION_USERS = "users";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_album);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        receiveAlbumFromIntent();


        if (currentAlbum != null) {
            populateAlbumData();
            fetchCurrentUserDetails();
            setupCommentsSection();
            setUpLikedSection();
            setupReminderSection();
            setupListeners();
        } else {
            Toast.makeText(this, "Error loading album", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupReminderSection() {
        reminderViewModel = new ViewModelProvider(this).get(ReminderViewModel.class);

        reminderViewModel.getStatusMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(ViewAlbumActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });

        reminderViewModel.getNeedExactAlarmPermission().observe(this, needsPermission -> {
            if (Boolean.TRUE.equals(needsPermission) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                reminderViewModel.clearPermissionFlag();
                Intent settingsIntent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(settingsIntent);
            }
        });
    }
    private void showDateTimePicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
                return;
            }
        }

        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            new TimePickerDialog(this, (timeView, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, 0);

                reminderViewModel.scheduleAlbumReminder(
                        calendar.getTimeInMillis(),
                        currentAlbum.getAlbumName()
                );
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void setUpLikedSection() {
        likeViewModel = new ViewModelProvider(this).get(LikeViewModel.class);
        likeViewModel.getIsLiked().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                if(Boolean.TRUE.equals(aBoolean)){
                    btnAddToLike.setImageResource(R.drawable.liked);
                }else{
                    btnAddToLike.setImageResource(R.drawable.unliked);
                }
            }
        });
        likeViewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                boolean isLoading = Boolean.TRUE.equals(aBoolean);
                if(isLoading){
                    progressBar.setVisibility(View.VISIBLE);
                }
                else{
                    progressBar.setVisibility(View.GONE);
                }
                btnAddToLike.setEnabled(!isLoading);
                btnPostComment.setEnabled(!isLoading);
            }
        });
        likeViewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String s) {
                if(s!=null && !s.isEmpty()){
                    Toast.makeText(ViewAlbumActivity.this, s, Toast.LENGTH_SHORT).show();
                }
            }
        });
        if(currentAlbum.getAlbumId()!=null){
            likeViewModel.checkIfLiked(currentAlbum.getAlbumId());
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        ivAlbumCover = findViewById(R.id.ivAlbumCover);
        tvAlbumName = findViewById(R.id.tvAlbumName);
        tvBandName = findViewById(R.id.tvBandName);
        btnAppleMusic = findViewById(R.id.btnAppleMusic);
        btnSpotify = findViewById(R.id.btnSpotify);
        tvReleaseDate = findViewById(R.id.tvReleaseDate);
        tvNumberOfSongs = findViewById(R.id.tvNumberOfSongs);
        tvRecordLabel = findViewById(R.id.tvRecordLabel);
        tvGenres = findViewById(R.id.tvGenres);
        btnAddToLike = findViewById(R.id.btnAddToLike);
        btnAddReminder = findViewById(R.id.btnAddReminder);

        // Comment Views
        rbUserRating = findViewById(R.id.rbUserRating);
        etCommentInput = findViewById(R.id.etComment);
        btnPostComment = findViewById(R.id.btnSubmitReview);
        rvComments = findViewById(R.id.rvReviews);
        progressBar = findViewById(R.id.progressBarViewComments);
    }

    private void receiveAlbumFromIntent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            currentAlbum = getIntent().getSerializableExtra("ALBUM_DATA", Album.class);
        } else {
            currentAlbum = (Album) getIntent().getSerializableExtra("ALBUM_DATA");
        }
    }

    private void populateAlbumData() {
        tvAlbumName.setText(currentAlbum.getAlbumName());
        tvBandName.setText(currentAlbum.getBandName());
        tvReleaseDate.setText("Released: " + currentAlbum.getReleaseDate());
        tvNumberOfSongs.setText("Tracks: " + currentAlbum.getNumberOfSongs());
        tvRecordLabel.setText("Label: " + currentAlbum.getRecordLabel());

        if (currentAlbum.getGenres() != null && !currentAlbum.getGenres().isEmpty()) {
            tvGenres.setText("Genres: " + TextUtils.join(", ", currentAlbum.getGenres()));
        } else {
            tvGenres.setText("Genres: None");
        }

        Bitmap bitmap = ImageUtils.convertBase64ToBitmap(currentAlbum.getImageUrl());
        if (bitmap != null) {
            ivAlbumCover.setImageBitmap(bitmap);
        } else {
            ivAlbumCover.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    // Grab the logged-in user's UID and look up their username in the "users" collection
    private void fetchCurrentUserDetails() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            currentUserId = user.getUid();
            db.collection(COLLECTION_USERS).document(currentUserId).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            // Adjust "username" if your users document uses "name" or "fullName"
                            String name = doc.getString("username");
                            if (name == null) name = doc.getString("fullname");
                            if(name==null) name = doc.getString("bandName");
                            if (name != null && !name.isEmpty()) {
                                currentUserName = name;
                            }
                        }
                    });
        }
    }

    // Set up the RecyclerView, Adapter (with delete callback), and ViewModel observer
    private void setupCommentsSection() {
        rvComments.setLayoutManager(new LinearLayoutManager(this));

        commentAdapter = new CommentAdapter(currentUserId, new OnCommentDeleteListener() {
            @Override
            public void onDeleteComment(Comment comment) {
                if (currentAlbum.getAlbumId() != null && comment.getCommentId() != null) {
                    commentViewModel.removeComment(currentAlbum.getAlbumId(), comment.getCommentId());
                    Toast.makeText(ViewAlbumActivity.this, "Comment deleted", Toast.LENGTH_SHORT).show();
                }
            }
        });
        rvComments.setAdapter(commentAdapter);

        commentViewModel = new ViewModelProvider(this).get(CommentViewModel.class);
        commentViewModel.getComments().observe(this, new Observer<List<Comment>>() {
            @Override
            public void onChanged(List<Comment> comments) {
                commentAdapter.setComments(comments);
            }
        });
        commentViewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                if(aBoolean){
                    progressBar.setVisibility(View.VISIBLE);
                }else{
                    progressBar.setVisibility(View.GONE);
                }
                btnPostComment.setEnabled(!aBoolean);
            }
        });
        commentViewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String s) {
                if(s!=null&&!s.isEmpty()) {
                    Toast.makeText(ViewAlbumActivity.this, s, Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Load existing comments for this album from Firestore
        if (currentAlbum.getAlbumId() != null) {
            commentViewModel.loadComments(currentAlbum.getAlbumId());
        }
    }

    private void setupListeners() {
        btnAddToLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                likeViewModel.toggleLike(currentAlbum);
            }
        });
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnAppleMusic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(currentAlbum.getAppleMusicLink());
            }
        });

        btnSpotify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(currentAlbum.getSpotifyLink());
            }
        });

        // Handle posting a new rating + optional comment
        btnPostComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int stars = (int) rbUserRating.getRating();
                String commentText = etCommentInput.getText().toString().trim();

                if (currentAlbum.getAlbumId() == null) {
                    Toast.makeText(ViewAlbumActivity.this, "Album ID missing", Toast.LENGTH_SHORT).show();
                    return;
                }

                Comment newComment = new Comment(currentUserId, currentUserName, stars, commentText);
                commentViewModel.postComment(currentAlbum.getAlbumId(), newComment);

                // Reset input fields after posting
                etCommentInput.setText("");
                rbUserRating.setRating(5);
                Toast.makeText(ViewAlbumActivity.this, "Review posted!", Toast.LENGTH_SHORT).show();
            }
        });
        btnAddReminder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDateTimePicker();
            }
        });
    }

    private void openUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            Toast.makeText(this, "No link available", Toast.LENGTH_SHORT).show();
            return;
        }

        String formattedUrl = rawUrl.trim();
        if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
            formattedUrl = "https://" + formattedUrl;
        }

        try {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl));
            startActivity(browserIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open link", Toast.LENGTH_SHORT).show();
        }
    }
}