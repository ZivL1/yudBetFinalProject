package com.katza.yudbetfinalproject.repositories;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.katza.yudbetfinalproject.models.Comment;

import java.util.ArrayList;
import java.util.List;

public class CommentRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final String ALBUM_COLLECTION_NAME = "albums", COMMENT_COLLECTION_NAME = "comments";

    // Fetch all comments for one specific album
    public void fetchComments(String albumId, MutableLiveData<List<Comment>> commentsLiveData, MutableLiveData<Boolean> isLoading, MutableLiveData<String> errorMessage) {
        db.collection(ALBUM_COLLECTION_NAME)
                .document(albumId)
                .collection(COMMENT_COLLECTION_NAME)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshots) {
                        List<Comment> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Comment c = doc.toObject(Comment.class);
                            if (c != null) {
                                c.setCommentId(doc.getId());
                                list.add(c);
                            }
                        }
                        isLoading.setValue(false);
                        commentsLiveData.setValue(list);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        isLoading.setValue(false);
                        errorMessage.setValue(e.getMessage());
                        commentsLiveData.setValue(new ArrayList<>());
                    }
                });
    }

    // Add a new comment to the album's subcollection, update averageRating, then refresh the list
    public void addComment(String albumId, Comment newComment, MutableLiveData<List<Comment>> commentsLiveData, MutableLiveData<Boolean> isLoading, MutableLiveData<String> errorMessage) {
        db.collection(ALBUM_COLLECTION_NAME)
                .document(albumId)
                .collection(COMMENT_COLLECTION_NAME)
                .add(newComment)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference docRef) {
                        recalculateAverageRating(albumId);
                        CommentRepository.this.fetchComments(albumId, commentsLiveData, isLoading, errorMessage);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        errorMessage.setValue(e.getMessage());
                        isLoading.setValue(false);
                    }
                });
    }

    // Delete a specific comment by its document ID, update averageRating, then refresh the list
    public void deleteComment(String albumId, String commentId, MutableLiveData<List<Comment>> commentsLiveData, MutableLiveData<Boolean> isLoading, MutableLiveData<String> errorMessage) {
        db.collection(ALBUM_COLLECTION_NAME)
                .document(albumId)
                .collection(COMMENT_COLLECTION_NAME)
                .document(commentId)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        recalculateAverageRating(albumId);
                        CommentRepository.this.fetchComments(albumId, commentsLiveData, isLoading, errorMessage);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        errorMessage.setValue(e.getMessage());
                        isLoading.setValue(false);
                    }
                });
    }

    // Recalculate rounded integer average rating (defaults to 3 when there are no comments)
    private void recalculateAverageRating(String albumId) {
        db.collection(ALBUM_COLLECTION_NAME)
                .document(albumId)
                .collection(COMMENT_COLLECTION_NAME)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshots) {
                        int count = 0;
                        int sum = 0;
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Comment c = doc.toObject(Comment.class);
                            if (c != null) {
                                sum += c.getStars();
                                count++;
                            }
                        }
                        int average = (count == 0) ? 3 : (int) Math.round((double) sum / count);
                        db.collection(ALBUM_COLLECTION_NAME)
                                .document(albumId)
                                .update("averageRating", average);
                    }
                });
    }
}