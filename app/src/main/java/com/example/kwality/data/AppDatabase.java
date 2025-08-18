package com.example.kwality.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.kwality.dao.SettingsDao;
import com.example.kwality.model.SettingsEntity;


@Database(
        entities = { SettingsEntity.class },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract SettingsDao settingsDao();

    public static AppDatabase get(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "kwality.db"
                    )
                            // .fallbackToDestructiveMigration() // optional
                            // .allowMainThreadQueries()         // only if you really want it
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
