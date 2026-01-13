package com.gmail.deniska1406sme.testproject.model;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


import java.util.Date;

@Document(collection = "notes")
public class Note {

    @Id
    private ObjectId id;

    private String title;
    private String text;

    @CreatedDate
    private Date created;
    private NoteTag tag;

    public Note() {
    }

    public Note(ObjectId id, String title, String text, Date created, NoteTag tag) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.created = created;
        this.tag = tag;
    }

    public Note(String title, String text, NoteTag tag) {
        this.title = title;
        this.text = text;
        this.tag = tag;
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public NoteTag getTag() {
        return tag;
    }

    public void setTag(NoteTag tag) {
        this.tag = tag;
    }

    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", created=" + created +
                ", text='" + text + '\'' +
                ", tag=" + tag +
                '}';
    }
}
