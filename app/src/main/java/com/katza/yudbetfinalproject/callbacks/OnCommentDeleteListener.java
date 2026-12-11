package com.katza.yudbetfinalproject.callbacks;

import com.katza.yudbetfinalproject.models.Comment;

public interface OnCommentDeleteListener {
    void onDeleteComment(Comment comment);
}