package com.example.kyrsovayawork;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {User.class, Note.class}, version = 4)
public abstract class AppDatabase extends RoomDatabase {

    public abstract AppDao appDao();
    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "kyrsovaya_notes_db")
                    .fallbackToDestructiveMigration() // Защита от крашей при изменении таблиц
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}
