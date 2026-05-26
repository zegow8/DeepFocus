package com.example.pomodoroapp.data.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "presets")
public class Preset {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private String name;
    private int studySeconds;
    private int breakSeconds;
    private String category;
    private String ringtone;
    private boolean vibrate;
    private int orderIndex;

    public Preset(int userId, String name, int studySeconds, int breakSeconds,
                  String category, String ringtone, boolean vibrate, int orderIndex) {
        this.userId = userId;
        this.name = name;
        this.studySeconds = studySeconds;
        this.breakSeconds = breakSeconds;
        this.category = category;
        this.ringtone = ringtone;
        this.vibrate = vibrate;
        this.orderIndex = orderIndex;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getStudySeconds() { return studySeconds; }
    public void setStudySeconds(int studySeconds) { this.studySeconds = studySeconds; }
    public int getBreakSeconds() { return breakSeconds; }
    public void setBreakSeconds(int breakSeconds) { this.breakSeconds = breakSeconds; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getRingtone() { return ringtone; }
    public void setRingtone(String ringtone) { this.ringtone = ringtone; }
    public boolean isVibrate() { return vibrate; }
    public void setVibrate(boolean vibrate) { this.vibrate = vibrate; }
    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
}