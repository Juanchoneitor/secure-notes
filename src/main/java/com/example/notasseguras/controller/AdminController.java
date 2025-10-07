package com.example.securenotes.controller;

import com.example.securenotes.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final UserRepository userRepository;
    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public Object listUsers() {
        // devolver datos no sensibles
        return userRepository.findAll().stream().map(u -> {
            return new java.util.HashMap<String, Object>() {{
                put("id", u.getId());
                put("email", u.getEmail());
                put("roles", u.getRoles());
                put("lockedUntil", u.getLockoutUntil());
            }};
        }).toList();
    }
}
