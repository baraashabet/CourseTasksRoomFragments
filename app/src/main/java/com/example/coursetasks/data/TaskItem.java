package com.example.coursetasks.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskItem {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "course_name")
    public String courseName;

    @ColumnInfo(name = "details")
    public String details;

    @ColumnInfo(name = "due_date")
    public String dueDate;

    @ColumnInfo(name = "priority")
    public int priority;

    @ColumnInfo(name = "is_completed")
    public boolean completed;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public TaskItem(String title, String courseName, String details, String dueDate,
                    int priority, boolean completed, long createdAt) {
        this.title = title;
        this.courseName = courseName;
        this.details = details;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = completed;
        this.createdAt = createdAt;
    }
}
