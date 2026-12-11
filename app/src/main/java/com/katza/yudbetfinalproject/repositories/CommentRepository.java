package com.katza.yudbetfinalproject.repositories;

import androidx.lifecycle.MutableLiveData;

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
    private String ALBUM_COLLECTION_NAME = "albums", COMMENT_COLLECTION_NAME = "comments";

    // Fetch all comments for one specific album
    public void fetchComments(String albumId, MutableLiveData<List<Comment>> commentsLiveData) {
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
                        commentsLiveData.setValue(list);
                    }
                });
    }

    // Add a new comment to the album's subcollection, then refresh the list
    public void addComment(String albumId, Comment newComment, MutableLiveData<List<Comment>> commentsLiveData) {
        db.collection(ALBUM_COLLECTION_NAME)
                .document(albumId)
                .collection(COMMENT_COLLECTION_NAME)
                .add(newComment)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference docRef) {
                        CommentRepository.this.fetchComments(albumId, commentsLiveData);
                    }
                });
    }

    // Delete a specific comment by its document ID, then refresh the list
    public void deleteComment(String albumId, String commentId, MutableLiveData<List<Comment>> commentsLiveData) {
        db.collection("albums")
                .document(albumId)
                .collection("comments")
                .document(commentId)
                .delete()
                .addOnSuccessListener(unused -> fetchComments(albumId, commentsLiveData));
    }
}