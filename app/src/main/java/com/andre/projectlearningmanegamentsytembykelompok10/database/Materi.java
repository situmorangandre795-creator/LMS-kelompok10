package com.andre.projectlearningmanegamentsytembykelompok10.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "materi")
public class Materi {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String mataPelajaran;
    public String description;
    public String type; // PDF, Word, PPT, Link
    public String contentUrl;
    public String guruName;
    public long timestamp;

    public Materi(String title, String mataPelajaran, String description, String type, String contentUrl, String guruName, long timestamp) {
        this.title = title;
        this.mataPelajaran = mataPelajaran;
        this.description = description;
        this.type = type;
        this.contentUrl = contentUrl;
        this.guruName = guruName;
        this.timestamp = timestamp;
    }
}