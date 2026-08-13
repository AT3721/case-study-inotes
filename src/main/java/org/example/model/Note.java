package org.example.model;

import java.sql.Timestamp;

public class Note {
    private int id;
    private int typeId;
    private String typeName;
    private String title;
    private String content;
    private Timestamp dueTime;

    public Note() {
    }

    public Note(int id, int typeId, String title, String content) {
        this.id = id;
        this.typeId = typeId;
        this.title = title;
        this.content = content;
    }

    public Note(int id, int typeId, String title, String content, Timestamp dueTime) {
        this.id = id;
        this.typeId = typeId;
        this.title = title;
        this.content = content;
        this.dueTime = dueTime;
    }

    public Note(int id, int typeId, String typeName, String title, String content) {
        this.id = id;
        this.typeId = typeId;
        this.typeName = typeName;
        this.title = title;
        this.content = content;
    }

    public Note(int id, int typeId, String typeName, String title, String content, Timestamp dueTime) {
        this.id = id;
        this.typeId = typeId;
        this.typeName = typeName;
        this.title = title;
        this.content = content;
        this.dueTime = dueTime;
    }

    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public Timestamp getDueTime() {
        return dueTime;
    }

    public void setDueTime(Timestamp dueTime) {
        this.dueTime = dueTime;
    }
}
