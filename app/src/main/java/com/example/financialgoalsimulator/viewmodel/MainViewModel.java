package com.example.financialgoalsimulator.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.financialgoalsimulator.Goal;
import com.example.financialgoalsimulator.repository.FirebaseRepository;
import java.util.List;

public class MainViewModel extends AndroidViewModel {
    private FirebaseRepository repository;
    private MutableLiveData<String> currentUser;
    private MutableLiveData<String> errorMessage;
    private MutableLiveData<Boolean> isLoading;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new FirebaseRepository();
        currentUser = new MutableLiveData<>();
        errorMessage = new MutableLiveData<>();
        isLoading = new MutableLiveData<>(false);
    }

    public LiveData<List<Goal>> getGoalsForUser(String userId) {
        return repository.getGoalsLiveData();
    }

    public LiveData<String> getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(String user) {
        currentUser.setValue(user);
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void deleteGoal(Goal goal) {
        isLoading.setValue(true);
        repository.deleteGoal(goal.getId()).thenAccept(success -> {
            isLoading.postValue(false);
            if (!success) {
                errorMessage.postValue("Failed to delete goal");
            }
        }).exceptionally(throwable -> {
            isLoading.postValue(false);
            errorMessage.postValue("Failed to delete goal: " + throwable.getMessage());
            return null;
        });
    }
}
