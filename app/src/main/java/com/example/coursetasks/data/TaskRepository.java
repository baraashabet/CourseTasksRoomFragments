package com.example.coursetasks.data;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

public class TaskRepository {
    private final TaskDao taskDao;

    public TaskRepository(Application application) {
        TaskDatabase database = TaskDatabase.getDatabase(application);
        taskDao = database.taskDao();
    }

    public LiveData<List<TaskItem>> getTasks(String filter, String search) {
        return taskDao.getTasks(filter, search);
    }

    public LiveData<TaskItem> getTaskById(long taskId) {
        return taskDao.getTaskById(taskId);
    }

    public void insert(TaskItem task) {
        TaskDatabase.databaseExecutor.execute(() -> taskDao.insert(task));
    }

    public void update(TaskItem task) {
        TaskDatabase.databaseExecutor.execute(() -> taskDao.update(task));
    }

    public void delete(TaskItem task) {
        TaskDatabase.databaseExecutor.execute(() -> taskDao.delete(task));
    }

    public void setCompleted(long taskId, boolean completed) {
        TaskDatabase.databaseExecutor.execute(() -> taskDao.updateCompletion(taskId, completed));
    }
}
