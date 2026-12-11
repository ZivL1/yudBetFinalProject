package com.katza.yudbetfinalproject.models;

public class Comment {
    private String whoTyped,comment,userId,commentId;
    private int stars;

    public Comment() {} // Required empty constructor for Firestore

    public Comment(String userId, String whoTyped, int stars, String comment) {
        this.userId = userId;
        this.whoTyped = whoTyped;
        this.stars = stars;
        this.comment = comment;
    }

    public String getCommentId() { return commentId; }
    public void setCommentId(String commentId) { this.commentId = commentId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getWhoTyped() { return whoTyped; }
    public void setWhoTyped(String whoTyped) { this.whoTyped = whoTyped; }

    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
