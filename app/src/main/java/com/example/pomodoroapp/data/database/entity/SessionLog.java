package com.example.pomodoroapp.data.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "session_logs")
public class SessionLog {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private long timestamp;
    private int studySeconds;
    private int breakSeconds;
    private boolean completed;

    public SessionLog(int userId, long timestamp, int studySeconds, int breakSeconds, boolean completed) {
        this.userId = userId;
        this.timestamp = timestamp;
        this.studySeconds = studySeconds;
        this.breakSeconds = breakSeconds;
        this.completed = completed;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public int getStudySeconds() { return studySeconds; }
    public void setStudySeconds(int studySeconds) { this.studySeconds = studySeconds; }
    public int getBreakSeconds() { return breakSeconds; }
    public void setBreakSeconds(int breakSeconds) { this.breakSeconds = breakSeconds; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}