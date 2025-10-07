package com.example.securenotes.repository;

import com.example.securenotes.model.Note;
import com.example.securenotes.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByOwner(User owner);
}
