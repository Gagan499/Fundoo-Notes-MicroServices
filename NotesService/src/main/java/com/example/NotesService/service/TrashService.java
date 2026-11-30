package com.example.NotesService.service;

public interface TrashService {
    void permanentlyDeleteTrashedNotes(Long NoteId, Long UserId);
}
