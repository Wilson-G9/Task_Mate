package com.example.taskmate.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String notes;
    public Long dueDateMillis;
    public Long reminderMillis;

    public boolean isCompleted;


    public Long completedAtMillis;
}
