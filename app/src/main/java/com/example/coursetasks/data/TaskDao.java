package com.example.coursetasks.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(TaskItem task);

    @Update
    void update(TaskItem task);

    @Delete
    void delete(TaskItem task);

    @Query("DELETE FROM tasks")
    void deleteAll();

    @Query("UPDATE tasks SET is_completed = :completed WHERE id = :taskId")
    void updateCompletion(long taskId, boolean completed);

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    LiveData<TaskItem> getTaskById(long taskId);

    @Query("SELECT * FROM tasks " +
            "WHERE (:filter = 'all' " +
            "OR (:filter = 'active' AND is_completed = 0) " +
            "OR (:filter = 'completed' AND is_completed = 1)) " +
            "AND (:search = '' " +
            "OR title LIKE '%' || :search || '%' " +
            "OR course_name LIKE '%' || :search || '%' " +
            "OR details LIKE '%' || :search || '%') " +
            "ORDER BY is_completed ASC, priority DESC, due_date ASC, created_at DESC")
    LiveData<List<TaskItem>> getTasks(String filter, String search);

}
