package com.gmail.deniska1406sme.testproject.services;

import com.gmail.deniska1406sme.testproject.dto.NoteDTO;
import com.gmail.deniska1406sme.testproject.mapper.NoteMapper;
import com.gmail.deniska1406sme.testproject.model.Note;
import com.gmail.deniska1406sme.testproject.model.NoteTag;
import com.gmail.deniska1406sme.testproject.repositories.NoteRepository;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NoteServiceImplementation implements NoteService {

    private final NoteRepository noteRepository;
    private final MongoTemplate mongoTemplate;

    public NoteServiceImplementation(NoteRepository noteRepository, MongoTemplate mongoTemplate) {
        this.noteRepository = noteRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public String saveNote(NoteDTO noteDTO) {
        Note note = NoteMapper.toNote(noteDTO);
        Note savedNote = noteRepository.save(note);
        return savedNote.getId().toHexString();
    }

    @Override
    public void deleteNoteById(String id) {
        if (!noteRepository.existsById(getObjectId(id))) {
            throw new RuntimeException("Note with id " + id + " not found");
        }

        noteRepository.deleteById(getObjectId(id));
    }

    @Override
    public void updateNote(NoteDTO noteDTO) {
        String id = noteDTO.getId();
        if (!noteRepository.existsById(getObjectId(id))) {
            throw new RuntimeException("Note with id " + id + " not found");
        }

        Query query = new Query(Criteria.where("_id").is(getObjectId(id)));
        Update update = new Update();
        if (noteDTO.getTitle() != null && !noteDTO.getTitle().isBlank()) {
            update.set("title", noteDTO.getTitle());
        }
        if (noteDTO.getText() != null && !noteDTO.getText().isBlank()) {
            update.set("text", noteDTO.getText());
        }
        if (noteDTO.getTag() != null) {
            update.set("tag", noteDTO.getTag());
        }
        //I think it makes more sense if the user can't change the note's creation date.

        mongoTemplate.updateFirst(query, update, Note.class);
    }

    @Override
    public LinkedHashMap<String, Integer> getStats(String id) {
        Note note = noteRepository.findById(getObjectId(id))
                .orElseThrow(() -> new RuntimeException("Note not found"));

        String[] words = note.getText()
                .toLowerCase()
                .split("[^\\p{L}]+");

        Map<String, Integer> stats = Arrays.stream(words)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toMap(
                        s -> s,
                        s -> 1,
                        Integer::sum
                ));

        return stats.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue,
                        LinkedHashMap::new
                ));
    }

    @Override
    public Page<NoteDTO> getNotes(NoteTag tag, Pageable pageable) {
        Page<Note> notes;
        if (tag != null) {
            notes = noteRepository.findByTag(tag, pageable);
        } else {
            notes = noteRepository.findAll(pageable);
        }
        return notes.map(note -> NoteMapper.toNoteDTO(note.getId(), note.getTitle(), note.getCreated()));
    }

    @Override
    public NoteDTO getText(String id) {
        Note note = noteRepository.findById(getObjectId(id))
                .orElseThrow(() -> new RuntimeException("Note not found"));

        NoteDTO noteDTO = new NoteDTO();
        noteDTO.setId(note.getId().toHexString());
        noteDTO.setText(note.getText());

        return noteDTO;
    }

    private ObjectId getObjectId(String id) {
        return new ObjectId(id);
    }
}
