package com.katza.yudbetfinalproject.adapters;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.katza.yudbetfinalproject.R;
import com.katza.yudbetfinalproject.callbacks.OnCommentDeleteListener;
import com.katza.yudbetfinalproject.models.Comment;

import java.util.ArrayList;
import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentViewHolder> {

    private List<Comment> commentList = new ArrayList<>();
    private final String currentUserId;
    private final OnCommentDeleteListener deleteListener;

    public CommentAdapter(String currentUserId, OnCommentDeleteListener deleteListener) {
        this.currentUserId = currentUserId;
        this.deleteListener = deleteListener;
    }

    public void setComments(List<Comment> newComments) {
        this.commentList = newComments;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        Comment comment = commentList.get(position);

        // 1. Set author name and build visual stars string (e.g., 4 -> "★★★★☆")
        holder.tvAuthor.setText(comment.getWhoTyped());
        holder.tvStars.setText(buildStarString(comment.getStars()));

        // 2. Show or hide the comment text (always include an else for RecyclerView recycling!)
        if (comment.getComment() != null && !comment.getComment().trim().isEmpty()) {
            holder.tvCommentText.setVisibility(View.VISIBLE);
            holder.tvCommentText.setText(comment.getComment());
        } else {
            holder.tvCommentText.setVisibility(View.GONE);
        }

        // 3. Ownership check: Show the 3-dot button ONLY if the logged-in user wrote this comment
        if (currentUserId != null && currentUserId.equals(comment.getUserId())) {
            holder.btnMenu.setVisibility(View.VISIBLE);
            holder.btnMenu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDeletePopupMenu(v, comment);
                }
            });
        } else {
            holder.btnMenu.setVisibility(View.GONE);
            holder.btnMenu.setOnClickListener(null);
        }
    }

    // Helper method to open a floating "Delete" menu anchored to the 3-dot icon
    private void showDeletePopupMenu(View anchorView, Comment comment) {
        PopupMenu popupMenu = new PopupMenu(anchorView.getContext(), anchorView);
        popupMenu.getMenu().add(0, 1, 0, "Delete");

        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == 1 && deleteListener != null) {
                    deleteListener.onDeleteComment(comment);
                    return true;
                }
                return false;
            }
        });
        popupMenu.show();
    }

    // Helper method to convert an integer (0-5) into filled and empty star characters
    private String buildStarString(int stars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= stars ? "★" : "☆");
        }
        return sb.toString();
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }
}