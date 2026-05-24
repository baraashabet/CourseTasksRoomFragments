package com.example.coursetasks.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {TaskItem.class}, version = 1, exportSchema = false)
public abstract class TaskDatabase extends RoomDatabase {
    private static final String DATABASE_NAME = "course_tasks_database_empty";
    private static final int THREAD_COUNT = 4;

    private static volatile TaskDatabase instance;
    public static final ExecutorService databaseExecutor =
            Executors.newFixedThreadPool(THREAD_COUNT);

    public abstract TaskDao taskDao();

    public static TaskDatabase getDatabase(final Context context) {
        if (instance == null) {
            synchronized (TaskDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    TaskDatabase.class,
                                    DATABASE_NAME)
                            .build();
                }
            }
        }
        return instance;
    }
}
