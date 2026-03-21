package com.example.myfirstapp.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.myfirstapp.model.WorkoutSession;

import java.util.List;

@Dao
public interface WorkoutSessionDao {
    @Query("SELECT * FROM workout_sessions")
    List<WorkoutSession> getAll();

    @Query("SELECT * FROM workout_sessions ORDER BY startTimeMillis DESC")
    LiveData<List<WorkoutSession>> getAllLiveData();

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    WorkoutSession getById(String id);

    @Query("SELECT * FROM workout_sessions WHERE startTimeMillis >= :start AND startTimeMillis <= :end")
    List<WorkoutSession> getInRange(long start, long end);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(WorkoutSession session);

    @Update
    void update(WorkoutSession session);

    @Delete
    void delete(WorkoutSession session);

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    void deleteById(String id);
}
