package com.katza.yudbetfinalproject.adapters;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.katza.yudbetfinalproject.R;

public class AlbumViewHolder extends RecyclerView.ViewHolder {
    public ImageView ivCover;
    public TextView tvAlbumName, tvBandName, tvGenres, tvRating;

    public AlbumViewHolder(@NonNull View itemView) {
        super(itemView);
        ivCover = itemView.findViewById(R.id.ivItemCover);
        tvAlbumName = itemView.findViewById(R.id.tvItemAlbumName);
        tvBandName = itemView.findViewById(R.id.tvItemBandName);
        tvGenres = itemView.findViewById(R.id.tvItemGenres);
        tvRating = itemView.findViewById(R.id.tvItemRating);
    }
}