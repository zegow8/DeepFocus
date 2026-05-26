package com.example.pomodoroapp.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.pomodoroapp.data.database.entity.SessionLog;
import java.util.List;

@Dao
public interface SessionLogDao {
    @Insert
    long insert(SessionLog sessionLog);

    @Query("SELECT * FROM session_logs WHERE userId = :userId AND timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    List<SessionLog> getSessionsBetween(int userId, long startTime, long endTime);

    @Query("SELECT SUM(studySeconds) FROM session_logs WHERE userId = :userId AND timestamp >= :startTime AND timestamp <= :endTime")
    Integer getTotalStudySeconds(int userId, long startTime, long endTime);

    @Query("SELECT COUNT(*) FROM session_logs WHERE userId = :userId AND timestamp >= :startTime AND timestamp <= :endTime")
    int getSessionCount(int userId, long startTime, long endTime);

    @Query("SELECT AVG(studySeconds) FROM session_logs WHERE userId = :userId AND timestamp >= :startTime AND timestamp <= :endTime")
    Double getAverageStudySeconds(int userId, long startTime, long endTime);

    @Query("SELECT * FROM session_logs WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
    SessionLog getLastSession(int userId);
}