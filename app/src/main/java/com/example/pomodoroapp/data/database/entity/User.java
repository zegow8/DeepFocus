package com.example.pomodoroapp.data.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String username;
    private String passwordHash;
    private String photoPath;
    private String defaultRingtone;
    private boolean vibrateEnabled;

    public User(String username, String passwordHash, String defaultRingtone, boolean vibrateEnabled) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.defaultRingtone = defaultRingtone;
        this.vibrateEnabled = vibrateEnabled;
        this.photoPath = null;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public String getDefaultRingtone() { return defaultRingtone; }
    public void setDefaultRingtone(String defaultRingtone) { this.defaultRingtone = defaultRingtone; }
    public boolean isVibrateEnabled() { return vibrateEnabled; }
    public void setVibrateEnabled(boolean vibrateEnabled) { this.vibrateEnabled = vibrateEnabled; }
}