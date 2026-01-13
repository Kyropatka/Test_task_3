package com.gmail.deniska1406sme.testproject;

import com.gmail.deniska1406sme.testproject.controllers.NoteController;
import com.gmail.deniska1406sme.testproject.dto.NoteDTO;
import com.gmail.deniska1406sme.testproject.model.NoteTag;
import com.gmail.deniska1406sme.testproject.services.NoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = NoteController.class)
public class NoteControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NoteService noteService;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    public void testCreateNote() throws Exception {
        NoteDTO noteDTO = new NoteDTO(null, "Title", null, "text", NoteTag.BUSINESS);

        when(noteService.saveNote(any())).thenReturn("123");

        mockMvc.perform(post("/note")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noteDTO)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/note/123"));
    }

    @Test
    public void testCreateNote_withoutText() throws Exception {
        NoteDTO noteDTO = new NoteDTO(null, "Title", null, null, NoteTag.BUSINESS);

        when(noteService.saveNote(any())).thenReturn("123");

        mockMvc.perform(post("/note")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noteDTO)))
                .andExpect(status().isBadRequest());

    }

    @Test
    public void testDeleteNote() throws Exception {
        mockMvc.perform(delete("/note/123"))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testUpdateNote() throws Exception {
        NoteDTO noteDTO = new NoteDTO("123", "Title2", null, "text2", NoteTag.PERSONAL);

        mockMvc.perform(patch("/note/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noteDTO)))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetStats() throws Exception {
        when(noteService.getStats("123")).thenReturn(
                new LinkedHashMap<>() {{
                    put("note", 2);
                    put("is", 1);
                }}
        );

        mockMvc.perform(get("/note/stats/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note").value(2))
                .andExpect(jsonPath("$.is").value(1));
    }

    @Test
    public void testGetNotes() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);

        Page<NoteDTO> page = new PageImpl<>(
                List.of(new NoteDTO("1", "Title", new Date(), null, null)),
                pageable,
                1
        );

        when(noteService.getNotes(eq(NoteTag.BUSINESS), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/note/all?tag=BUSINESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Title"));
    }

    @Test
    public void testGetText() throws Exception {
        NoteDTO noteDTO = new NoteDTO("123", null, null, "text", null);

        when(noteService.getText("123")).thenReturn(noteDTO);

        mockMvc.perform(get("/note/text/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("text"));
    }
}
