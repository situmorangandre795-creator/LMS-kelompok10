package com.andre.projectlearningmanegamentsytembykelompok10.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quizzes")
public class Quiz {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public int guruId;
    public int timeLimitMinutes;

    public Quiz(String title, int guruId, int timeLimitMinutes) {
        this.title = title;
        this.guruId = guruId;
        this.timeLimitMinutes = timeLimitMinutes;
    }
}