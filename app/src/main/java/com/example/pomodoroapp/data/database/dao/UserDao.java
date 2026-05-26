package com.example.pomodoroapp.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.pomodoroapp.data.database.entity.User;

@Dao
public interface UserDao {
    @Insert
    long insert(User user);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    User getUserById(int userId);

    @Query("UPDATE users SET photoPath = :photoPath WHERE id = :userId")
    void updatePhotoPath(int userId, String photoPath);

    @Query("UPDATE users SET username = :username WHERE id = :userId")
    void updateUsername(int userId, String username);

    @Query("UPDATE users SET passwordHash = :newPasswordHash WHERE id = :userId AND passwordHash = :oldPasswordHash")
    int updatePassword(int userId, String oldPasswordHash, String newPasswordHash);

    @Query("UPDATE users SET vibrateEnabled = :enabled WHERE id = :userId")
    void updateVibrateEnabled(int userId, boolean enabled);

    @Query("UPDATE users SET defaultRingtone = :ringtone WHERE id = :userId")
    void updateDefaultRingtone(int userId, String ringtone);
}