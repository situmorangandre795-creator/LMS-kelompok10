package com.andre.projectlearningmanegamentsytembykelompok10.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {User.class, Materi.class, Quiz.class, Nilai.class, Forum.class, Question.class, Video.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract AppDao appDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "lms_database")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // Hanya untuk demo, idealnya pakai background thread
                    .build();
        }
        return instance;
    }
}