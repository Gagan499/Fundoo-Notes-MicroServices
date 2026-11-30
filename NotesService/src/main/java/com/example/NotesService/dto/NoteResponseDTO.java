package com.example.NotesService.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteResponseDTO implements Serializable {
    private Long noteId;
    private String title;
    private String content;
    private String color;
    private boolean archived;
    private boolean trashed;
    private LocalDateTime trashDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
