package com.example.pomodoroapp.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import com.example.pomodoroapp.data.database.entity.Preset;
import java.util.List;

@Dao
public interface PresetDao {
    @Insert
    long insert(Preset preset);

    // Urutkan dari ID TERBARU (paling besar) ke yang lama
    @Query("SELECT * FROM presets WHERE userId = :userId ORDER BY id DESC")
    List<Preset> getPresetsByUserId(int userId);

    @Query("SELECT * FROM presets WHERE id = :id AND userId = :userId LIMIT 1")
    Preset getPresetById(int id, int userId);

    @Update
    void update(Preset preset);

    @Delete
    void delete(Preset preset);

    @Query("UPDATE presets SET orderIndex = :newIndex WHERE id = :id AND userId = :userId")
    void updateOrderIndex(int id, int userId, int newIndex);

    @Query("SELECT MAX(orderIndex) FROM presets WHERE userId = :userId")
    int getMaxOrderIndex(int userId);
}