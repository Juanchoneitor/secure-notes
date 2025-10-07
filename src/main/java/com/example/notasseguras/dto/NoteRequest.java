package com.example.securenotes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class NoteRequest {
    @NotBlank
    private String title;

    @NotBlank
    @Size(max = 2000)
    private String content;

    // getters & setters
}
