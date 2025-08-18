package com.example.kwality.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.kwality.model.SettingsEntity;

@Dao
public interface SettingsDao {

    @Query("SELECT * FROM settings WHERE id = 'singleton' LIMIT 1")
    SettingsEntity get();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(SettingsEntity entity);
}
