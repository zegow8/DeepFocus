package com.example.pomodoroapp.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.pomodoroapp.data.database.entity.DailyGoal;
import java.util.List;

@Dao
public interface DailyGoalDao {
    @Insert
    long insert(DailyGoal dailyGoal);

    @Update
    void update(DailyGoal dailyGoal);

    @Query("SELECT * FROM daily_goals WHERE userId = :userId AND date = :date LIMIT 1")
    DailyGoal getGoalByDate(int userId, String date);

    @Query("UPDATE daily_goals SET achievedSeconds = achievedSeconds + :seconds WHERE userId = :userId AND date = :date")
    void addAchievedSeconds(int userId, String date, int seconds);

    @Query("SELECT * FROM daily_goals WHERE userId = :userId ORDER BY date DESC LIMIT 7")
    List<DailyGoal> getLast7DaysGoals(int userId);
}