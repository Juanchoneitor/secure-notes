package com.example.securenotes.controller;

import com.example.securenotes.dto.RegisterRequest;
import com.example.securenotes.model.User;
import com.example.securenotes.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.Set;

@RestController
@Validated
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest body) {
        String email = body.getEmail().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email ya registrado"));
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(body.getPassword()));
        user.setRoles(body.isAdmin() ? Set.of("ROLE_ADMIN", "ROLE_USER") : Set.of("ROLE_USER"));
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("id", user.getId(), "email", user.getEmail(), "roles", user.getRoles()));
    }

    @GetMapping("/auth/me")
    public ResponseEntity<?> me(@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        if (principal == null) return ResponseEntity.status(401).build();
        // devolvemos username y authorities
        return ResponseEntity.ok(Map.of(
            "email", principal.getUsername(),
            "roles", principal.getAuthorities()
        ));
    }
}
