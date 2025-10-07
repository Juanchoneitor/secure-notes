package com.example.securenotes.controller;

import com.example.securenotes.dto.NoteRequest;
import com.example.securenotes.model.Note;
import com.example.securenotes.model.User;
import com.example.securenotes.repository.NoteRepository;
import com.example.securenotes.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/notes")
@Validated
public class NoteController {
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    public NoteController(NoteRepository noteRepository, UserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    private User currentUser(UserDetails principal) {
        return userRepository.findByEmail(principal.getUsername()).orElseThrow();
    }

    @PostMapping
    public ResponseEntity<?> createNote(@AuthenticationPrincipal UserDetails principal,
                                        @Valid @RequestBody NoteRequest req) {
        User user = currentUser(principal);
        Note note = new Note();
        note.setTitle(req.getTitle());
        note.setContent(req.getContent());
        note.setOwner(user);
        noteRepository.save(note);
        return ResponseEntity.ok(note);
    }

    @GetMapping
    public ResponseEntity<?> listMyNotes(@AuthenticationPrincipal UserDetails principal) {
        User user = currentUser(principal);
        List<Note> notes = noteRepository.findByOwner(user);
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getNote(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id) {
        User user = currentUser(principal);
        return noteRepository.findById(id)
            .map(n -> {
                if (!n.getOwner().getId().equals(user.getId())) {
                    return ResponseEntity.status(403).build();
                }
                return ResponseEntity.ok(n);
            }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(@AuthenticationPrincipal UserDetails principal,
                                        @PathVariable Long id,
                                        @Valid @RequestBody NoteRequest req) {
        User user = currentUser(principal);
        return noteRepository.findById(id).map(n -> {
            if (!n.getOwner().getId().equals(user.getId())) {
                return ResponseEntity.status(403).build();
            }
            n.setTitle(req.getTitle());
            n.setContent(req.getContent());
            noteRepository.save(n);
            return ResponseEntity.ok(n);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNote(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id) {
        User user = currentUser(principal);
        return noteRepository.findById(id).map(n -> {
            if (!n.getOwner().getId().equals(user.getId())) {
                return ResponseEntity.status(403).build();
            }
            noteRepository.delete(n);
            return ResponseEntity.noContent().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
