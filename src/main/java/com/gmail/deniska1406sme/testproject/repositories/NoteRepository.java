package com.gmail.deniska1406sme.testproject.repositories;

import com.gmail.deniska1406sme.testproject.model.Note;
import com.gmail.deniska1406sme.testproject.model.NoteTag;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NoteRepository extends MongoRepository<Note, ObjectId> {

    Page<Note> findByTag(NoteTag tag, Pageable pageable);
}
