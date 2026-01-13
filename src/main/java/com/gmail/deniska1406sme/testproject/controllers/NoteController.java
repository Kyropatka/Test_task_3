package com.gmail.deniska1406sme.testproject.controllers;


import com.gmail.deniska1406sme.testproject.dto.NoteDTO;
import com.gmail.deniska1406sme.testproject.model.NoteTag;
import com.gmail.deniska1406sme.testproject.services.NoteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/note")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping()
    public ResponseEntity<Void> createNote(@Valid @RequestBody NoteDTO noteDTO) {

        String id = noteService.saveNote(noteDTO);
        URI location = URI.create("/note/" + id);
        return ResponseEntity.created(location).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable String id) {

        noteService.deleteNoteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/update")
    public ResponseEntity<Void> updateNote(@RequestBody NoteDTO noteDTO) {
        noteService.updateNote(noteDTO);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats/{id}")
    public ResponseEntity<LinkedHashMap<String, Integer>> stats(@PathVariable String id) {

        LinkedHashMap<String, Integer> map = noteService.getStats(id);
        return ResponseEntity.ok(map);
    }

    @GetMapping("/all")
    public ResponseEntity<Page<NoteDTO>> getNotes(@RequestParam(required = false) NoteTag tag, Pageable pageable) {

        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.Direction.DESC, "created");
        Page<NoteDTO> notes = noteService.getNotes(tag, pageable);
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/text/{id}")
    public ResponseEntity<NoteDTO> getText(@PathVariable String id) {

        NoteDTO noteDTO = noteService.getText(id);
        return ResponseEntity.ok(noteDTO);
    }
}
