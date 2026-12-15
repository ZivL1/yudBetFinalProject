package com.katza.yudbetfinalproject.adapters;

import android.graphics.Bitmap;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.katza.yudbetfinalproject.R;
import com.katza.yudbetfinalproject.callbacks.OnAlbumClickListener;
import com.katza.yudbetfinalproject.models.Album;
import com.katza.yudbetfinalproject.utils.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class AlbumAdapter extends RecyclerView.Adapter<AlbumViewHolder> {

    private List<Album> albumList = new ArrayList<>();
    private final OnAlbumClickListener listener;

    public AlbumAdapter(OnAlbumClickListener listener) {
        this.listener = listener;
    }

    // Called by MainActivity (via LiveData observer) whenever new albums arrive from Firebase
    public void setAlbums(List<Album> newAlbums) {
        this.albumList = newAlbums;
        notifyDataSetChanged();
    }

    // STEP 1: Creates a brand new empty row card from item_album.xml.
    // Runs ONLY enough times to fill the screen (+ a few extra rows for smooth scrolling), NOT for every item in the database.
    @NonNull
    @Override
    public AlbumViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_album, parent, false);
        return new AlbumViewHolder(view);
    }

    // STEP 2: Fills a card (holder) with actual data for a specific row (position).
    // Runs every time a row scrolls onto the screen, reusing old off-screen holders to save memory.
    @Override
    public void onBindViewHolder(@NonNull AlbumViewHolder holder, int position) {
        Album album = albumList.get(position);

        holder.tvAlbumName.setText(album.getAlbumName()); // using holder so instead of doing findViewById every time you scroll away and back, it does it once and remembers the view
        holder.tvBandName.setText(album.getBandName());
        holder.tvRating.setText("★ " + album.getAverageRating());

        // Always include an 'else' when binding recycled views so old data from a previous row doesn't get left behind
        if (album.getGenres() != null && !album.getGenres().isEmpty()) {
            holder.tvGenres.setText(TextUtils.join(", ", album.getGenres()));
        } else {
            holder.tvGenres.setText("");
        }

        // Convert Base64 string from Firestore into a Bitmap image
        Bitmap bitmap = ImageUtils.convertBase64ToBitmap(album.getImageUrl());
        if (bitmap != null) {
            holder.ivCover.setImageBitmap(bitmap);
        } else {
            holder.ivCover.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Send the clicked Album object back to MainActivity instead of opening Activities inside the adapter
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onAlbumClick(album);
            }
        });
    }

    // STEP 3: Tells RecyclerView how many total rows exist in the list
    @Override
    public int getItemCount() {
        return albumList.size();
    }
}