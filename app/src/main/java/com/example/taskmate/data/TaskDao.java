package com.example.taskmate.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    long insert(Task task);

    @Update
    int update(Task task);

    // ===== List =====
    @Query("SELECT * FROM tasks ORDER BY dueDateMillis ASC")
    List<Task> getAllTasks();

    @Query("SELECT * FROM tasks WHERE dueDateMillis BETWEEN :start AND :end ORDER BY dueDateMillis ASC")
    List<Task> getTasksForDay(long start, long end);

    @Query("SELECT * FROM tasks ORDER BY dueDateMillis ASC")
    LiveData<List<Task>> observeAllTasks();

    // ===== Done / Undone =====
    @Query("UPDATE tasks SET isCompleted = :done WHERE id = :taskId")
    void setCompleted(int taskId, boolean done);

    // ===== Stats cho Analysis =====
    @Query(
            "SELECT " +
                    " (SELECT COUNT(*) FROM tasks) AS total, " +
                    " (SELECT COUNT(*) FROM tasks WHERE isCompleted = 1) AS done, " +
                    " (SELECT COUNT(*) FROM tasks WHERE isCompleted = 0) AS pending, " +
                    " (SELECT COUNT(*) FROM tasks WHERE isCompleted = 0 AND dueDateMillis < :now) AS overdue"
    )
    LiveData<TaskStats> observeStats(long now);

    @Query("UPDATE tasks SET isCompleted = :done, completedAtMillis = :completedAt WHERE id = :taskId")
    void setCompletedWithTime(int taskId, boolean done, Long completedAt);

    @Query(
            "SELECT " +
                    " (SELECT COUNT(*) FROM tasks WHERE dueDateMillis BETWEEN :start AND :end) AS total, " +
                    " (SELECT COUNT(*) FROM tasks WHERE isCompleted = 1 AND dueDateMillis BETWEEN :start AND :end) AS done, " +
                    " (SELECT COUNT(*) FROM tasks WHERE isCompleted = 0 AND dueDateMillis BETWEEN :start AND :end) AS pending, " +
                    " (SELECT COUNT(*) FROM tasks WHERE isCompleted = 0 AND dueDateMillis BETWEEN :start AND :end AND dueDateMillis < :now) AS overdue"
    )
    LiveData<TaskStats> observeStatsInRange(long start, long end, long now);

    @Query("DELETE FROM tasks")
    void deleteAll();

    @Query("DELETE FROM tasks WHERE id = :taskId")
    void deleteTask(int taskId);

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND dueDateMillis BETWEEN :start AND :end ORDER BY dueDateMillis ASC")
    List<Task> getPendingTasksForDay(long start, long end);

    @Query("SELECT * FROM tasks WHERE id = :id")
    Task getTaskById(int id);

    @Query("UPDATE tasks SET status = :status WHERE id = :taskId")
    void updateStatus(int taskId, int status);
}
