package com.andre.projectlearningmanegamentsytembykelompok10.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "videos")
public class Video {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String url;
    public String description;
    public long timestamp;

    public Video(String title, String url, String description, long timestamp) {
        this.title = title;
        this.url = url;
        this.description = description;
        this.timestamp = timestamp;
    }
}