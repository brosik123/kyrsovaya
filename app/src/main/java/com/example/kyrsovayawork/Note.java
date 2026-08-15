package com.example.kyrsovayawork;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes_table")
public class Note {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;

    private String title;
    private String text;
    private String topic;
    private String priority;
    public Note() {
    }

    public Note(int userId, String title, String text, String topic, String priority) {
        this.userId = userId;
        this.title = title;
        this.text = text;
        this.topic = topic;
        this.priority = priority;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() {
        if (title != null && text != null && title.length() > text.length() && text.length() > 0) {
            return text;
        }
        return title;
    }

    public void setTitle(String title) { this.title = title; }

    public String getText() {
        if (title != null && text != null && title.length() > text.length() && text.length() > 0) {
            return title;
        }
        return text;
    }

    public void setText(String text) { this.text = text; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
}
