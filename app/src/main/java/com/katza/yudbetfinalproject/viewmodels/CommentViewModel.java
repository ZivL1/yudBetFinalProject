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
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public LiveData<List<Comment>> getComments() {
        return comments;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void loadComments(String albumId) {
        if(Boolean.TRUE.equals(isLoading.getValue())){
            return;
        }
        isLoading.setValue(true);
        errorMessage.setValue("");
        repository.fetchComments(albumId, comments,isLoading,errorMessage);
    }

    public void postComment(String albumId, Comment comment) {
        if(Boolean.TRUE.equals(isLoading.getValue())){
            return;
        }
        isLoading.setValue(true);
        errorMessage.setValue("");
        repository.addComment(albumId, comment, comments,isLoading,errorMessage);
    }

    public void removeComment(String albumId, String commentId) {
        if(Boolean.TRUE.equals(isLoading.getValue())){
            return;
        }
        isLoading.setValue(true);
        errorMessage.setValue("");
        repository.deleteComment(albumId, commentId, comments,isLoading,errorMessage);
    }
}