package com.andre.projectlearningmanegamentsytembykelompok10.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "forums")
public class Forum {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String topic;
    public String content;
    public int authorId;
    public long timestamp;

    public Forum(String topic, String content, int authorId, long timestamp) {
        this.topic = topic;
        this.content = content;
        this.authorId = authorId;
        this.timestamp = timestamp;
    }
}