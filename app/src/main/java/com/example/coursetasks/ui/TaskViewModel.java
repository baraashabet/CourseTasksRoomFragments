package com.example.coursetasks.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.coursetasks.data.TaskItem;
import com.example.coursetasks.data.TaskRepository;

import java.util.List;

public class TaskViewModel extends AndroidViewModel {
    private final TaskRepository repository;
    private final MutableLiveData<QueryState> queryState = new MutableLiveData<>();
    private final LiveData<List<TaskItem>> visibleTasks;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);
        queryState.setValue(new QueryState("all", ""));
        visibleTasks = Transformations.switchMap(
                queryState,
                state -> repository.getTasks(state.filter, state.search));
    }

    public LiveData<List<TaskItem>> getVisibleTasks() {
        return visibleTasks;
    }

    public LiveData<TaskItem> getTaskById(long taskId) {
        return repository.getTaskById(taskId);
    }

    public void setFilter(String filter) {
        QueryState current = currentState();
        queryState.setValue(new QueryState(filter, current.search));
    }

    public void setSearch(String search) {
        QueryState current = currentState();
        queryState.setValue(new QueryState(current.filter, search.trim()));
    }

    public void insert(TaskItem task) {
        repository.insert(task);
    }

    public void update(TaskItem task) {
        repository.update(task);
    }

    public void delete(TaskItem task) {
        repository.delete(task);
    }

    public void setCompleted(long taskId, boolean completed) {
        repository.setCompleted(taskId, completed);
    }

    private QueryState currentState() {
        QueryState current = queryState.getValue();
        if (current == null) {
            return new QueryState("all", "");
        }
        return current;
    }

    private static class QueryState {
        final String filter;
        final String search;

        QueryState(String filter, String search) {
            this.filter = filter;
            this.search = search;
        }
    }
}
