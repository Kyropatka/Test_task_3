package com.gmail.deniska1406sme.testproject.services;

import com.gmail.deniska1406sme.testproject.dto.NoteDTO;
import com.gmail.deniska1406sme.testproject.model.NoteTag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.LinkedHashMap;

public interface NoteService {

    String saveNote(NoteDTO noteDTO);

    void deleteNoteById(String id);

    void updateNote(NoteDTO noteDTO);

    LinkedHashMap<String, Integer> getStats(String id);

    Page<NoteDTO> getNotes(NoteTag tag, Pageable pageable);

    NoteDTO getText(String id);
}
