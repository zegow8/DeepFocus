package com.example.pomodoroapp.data.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "daily_goals")
public class DailyGoal {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private String date;
    private int targetSeconds;
    private int achievedSeconds;

    public DailyGoal(int userId, String date, int targetSeconds, int achievedSeconds) {
        this.userId = userId;
        this.date = date;
        this.targetSeconds = targetSeconds;
        this.achievedSeconds = achievedSeconds;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public int getTargetSeconds() { return targetSeconds; }
    public void setTargetSeconds(int targetSeconds) { this.targetSeconds = targetSeconds; }
    public int getAchievedSeconds() { return achievedSeconds; }
    public void setAchievedSeconds(int achievedSeconds) { this.achievedSeconds = achievedSeconds; }
}