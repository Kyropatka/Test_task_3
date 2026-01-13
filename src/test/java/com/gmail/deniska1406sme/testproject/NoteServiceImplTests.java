package com.gmail.deniska1406sme.testproject;


import com.gmail.deniska1406sme.testproject.dto.NoteDTO;
import com.gmail.deniska1406sme.testproject.model.Note;
import com.gmail.deniska1406sme.testproject.model.NoteTag;
import com.gmail.deniska1406sme.testproject.repositories.NoteRepository;
import com.gmail.deniska1406sme.testproject.services.NoteServiceImplementation;
import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NoteServiceImplTests {


    @Mock
    NoteRepository noteRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    NoteServiceImplementation noteService;

    @Test
    public void testCreateNote_success() {
        NoteDTO noteDTO = new NoteDTO(null, "Title", null, "Text", NoteTag.BUSINESS);

        when(noteRepository.save(any(Note.class))).thenAnswer(i -> {
            Note note = i.getArgument(0);
            note.setId(new ObjectId());
            return note;
        });

        String id = noteService.saveNote(noteDTO);

        assertNotNull(id);
        verify(noteRepository, times(1)).save(any(Note.class));
    }

    @Test
    public void testDeleteNote_shouldThrowException() {

        ObjectId id = new ObjectId();
        when(noteRepository.existsById(id)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> noteService.deleteNoteById(id.toHexString()));
    }

    @Test
    public void testDeleteNote_success() {
        ObjectId id = new ObjectId();

        when(noteRepository.existsById(id)).thenReturn(true);

        noteService.deleteNoteById(id.toHexString());

        verify(noteRepository, times(1)).existsById(id);
        verify(noteRepository, times(1)).deleteById(id);

    }


    @Test
    public void testUpdateNote_success() {

        String id = new ObjectId().toHexString();
        NoteDTO noteDTO = new NoteDTO(id, "Title", null, "Text", NoteTag.BUSINESS);

        when(noteRepository.existsById(any())).thenReturn(true);
        when(mongoTemplate.updateFirst(any(), any(), eq(Note.class))).thenReturn(UpdateResult.unacknowledged());

        noteService.updateNote(noteDTO);

        verify(noteRepository, times(1)).existsById(any());
        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(Note.class));
    }

    @Test
    public void testGetStats() {
        ObjectId id = new ObjectId();

        Note note = new Note();
        note.setId(new ObjectId());
        note.setText("note is just a note");

        when(noteRepository.findById(id)).thenReturn(Optional.of(note));

        LinkedHashMap<String, Integer> stats = noteService.getStats(id.toHexString());

        assertEquals(2, stats.get("note"));
        assertEquals(1, stats.get("is"));
        assertEquals(1, stats.get("just"));
        assertEquals(1, stats.get("a"));
    }

    @Test
    public void testGetNotes_filtered() {
        Pageable pageable = PageRequest.of(0, 10);

        ObjectId id = new ObjectId();
        Note note = new Note();
        note.setId(new ObjectId());
        note.setTitle("Title");
        note.setCreated(new Date());

        List<Note> notes = List.of(note);
        Page<Note> notePage = new PageImpl<>(notes, pageable, notes.size());

        when(noteRepository.findByTag(eq(NoteTag.BUSINESS), any())).thenReturn(notePage);

        Page<NoteDTO> result = noteService.getNotes(NoteTag.BUSINESS, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Title", result.getContent().get(0).getTitle());
    }

    @Test
    public void getText_success() {
        ObjectId id = new ObjectId();
        Note note = new Note();
        note.setId(new ObjectId());
        note.setText("note is just a note");

        when(noteRepository.findById(id)).thenReturn(Optional.of(note));

        NoteDTO noteDTO = noteService.getText(id.toHexString());

        assertEquals("note is just a note", noteDTO.getText());
    }

}
