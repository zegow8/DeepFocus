package com.example.pomodoroapp.data.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.pomodoroapp.data.database.dao.*;
import com.example.pomodoroapp.data.database.entity.*;

@Database(
        entities = {User.class, Preset.class, SessionLog.class, DailyGoal.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instance;

    public abstract UserDao userDao();
    public abstract PresetDao presetDao();
    public abstract SessionLogDao sessionLogDao();
    public abstract DailyGoalDao dailyGoalDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "pomodoro_database"
                            )
                            .build();
                }
            }
        }
        return instance;
    }
}