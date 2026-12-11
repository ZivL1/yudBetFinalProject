package com.katza.yudbetfinalproject.adapters;

import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.katza.yudbetfinalproject.R;

public class CommentViewHolder extends RecyclerView.ViewHolder {
    public TextView tvAuthor, tvStars, tvCommentText;
    public ImageButton btnMenu;

    public CommentViewHolder(@NonNull View itemView) {
        super(itemView);
        tvAuthor = itemView.findViewById(R.id.tvCommentAuthor);
        tvStars = itemView.findViewById(R.id.tvCommentStars);
        tvCommentText = itemView.findViewById(R.id.tvCommentText);
        btnMenu = itemView.findViewById(R.id.btnCommentMenu);
    }
}