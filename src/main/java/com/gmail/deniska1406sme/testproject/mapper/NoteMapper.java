package com.gmail.deniska1406sme.testproject.mapper;

import com.gmail.deniska1406sme.testproject.dto.NoteDTO;
import com.gmail.deniska1406sme.testproject.model.Note;
import org.bson.types.ObjectId;

import java.util.Date;

public class NoteMapper {

    public static NoteDTO toNoteDTO(Note note) {
        return new NoteDTO(
                note.getId() != null ? note.getId().toHexString() : null,
                note.getTitle(),
                note.getCreated(),
                note.getText(),
                note.getTag()
        );
    }

    public static NoteDTO toNoteDTO(ObjectId id, String title, Date created) {
        NoteDTO noteDTO = new NoteDTO();
        noteDTO.setId(id.toHexString());
        noteDTO.setTitle(title);
        noteDTO.setCreated(created);
        return noteDTO;
    }

    public static Note toNote(NoteDTO noteDTO) {
        return new Note(
                noteDTO.getTitle(),
                noteDTO.getText(),
                noteDTO.getTag()
        );
    }
}
