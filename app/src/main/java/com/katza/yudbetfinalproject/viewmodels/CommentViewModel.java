package com.katza.yudbetfinalproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.katza.yudbetfinalproject.models.Comment;
import com.katza.yudbetfinalproject.repositories.CommentRepository;
import java.util.List;

public class CommentViewModel extends ViewModel {
    private final CommentRepository repository = new CommentRepository();
    private final MutableLiveData<List<Comment>> comments = new MutableLiveData<>();

    public LiveData<List<Comment>> getComments() {
        return comments;
    }

    public void loadComments(String albumId) {
        repository.fetchComments(albumId, comments);
    }

    public void postComment(String albumId, Comment comment) {
        repository.addComment(albumId, comment, comments);
    }

    public void removeComment(String albumId, String commentId) {
        repository.deleteComment(albumId, commentId, comments);
    }
}