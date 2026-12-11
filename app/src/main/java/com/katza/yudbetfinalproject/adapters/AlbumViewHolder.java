package com.katza.yudbetfinalproject.adapters;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.katza.yudbetfinalproject.R;

// Holds references to the UI elements inside ONE row card.
// Runs findViewById() ONCE when the card is created so scrolling stays fast and smooth.
public class AlbumViewHolder extends RecyclerView.ViewHolder {
    ImageView ivCover;
    TextView tvAlbumName, tvBandName, tvGenres;

    public AlbumViewHolder(@NonNull View itemView) {
        super(itemView);
        ivCover = itemView.findViewById(R.id.ivItemCover);
        tvAlbumName = itemView.findViewById(R.id.tvItemAlbumName);
        tvBandName = itemView.findViewById(R.id.tvItemBandName);
        tvGenres = itemView.findViewById(R.id.tvItemGenres);
    }
}