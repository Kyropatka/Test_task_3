package com.gmail.deniska1406sme.testproject.dto;

import com.gmail.deniska1406sme.testproject.model.NoteTag;
import jakarta.validation.constraints.NotBlank;

import java.util.Date;

public class NoteDTO {

    private String id;

    @NotBlank(message = "Title cannot be blank")
    private String title;

    @NotBlank(message = "Text cannot be blank")
    private String text;

    private Date created;
    private NoteTag tag;

    public NoteDTO() {
    }

    public NoteDTO(String id, String title, Date created, String text, NoteTag tag) {
        this.id = id;
        this.title = title;
        this.created = created;
        this.text = text;
        this.tag = tag;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public NoteTag getTag() {
        return tag;
    }

    public void setTag(NoteTag tag) {
        this.tag = tag;
    }

    @Override
    public String toString() {
        return "NoteDTO{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", created=" + created +
                ", text='" + text + '\'' +
                ", tag=" + tag +
                '}';
    }
}
