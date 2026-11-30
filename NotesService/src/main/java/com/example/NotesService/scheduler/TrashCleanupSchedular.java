package com.example.NotesService.scheduler;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.NotesService.entity.Note;
import com.example.NotesService.repository.NoteRepository;
import com.example.NotesService.service.TrashService;

import lombok.extern.slf4j.Slf4j;

@Component 
@Slf4j 
public class TrashCleanupSchedular {
    private final NoteRepository noteRepository;
    private final TrashService trashService;
    private final int retentionDays;

    public TrashCleanupSchedular(NoteRepository noteRepository, TrashService trashService, @Value("${notes.trash.retention-days}") int retentionDays) {
        this.noteRepository = noteRepository;
        this.trashService = trashService;
        this.retentionDays = retentionDays;
    }

    @Scheduled (fixedDelayString = "${notes.trash.scheduler-interval-ms}")
    public void cleanupTrashedNotes() {
        log.info("Starting scheduled cleanup of trashed notes older than {} days", retentionDays);
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        for(Note note : noteRepository.findExpiredTrashedNotes(cutoff)) {
            try {
                trashService.permanentlyDeleteTrashedNotes(note.getNoteId(), note.getUserId());
            } catch (Exception e) {
                log.error("Error while permanently deleting trashed note with noteId: {} and userId: {}. Error: {}", note.getNoteId(), note.getUserId(), e.getMessage());
            }
        }
        log.info("Completed scheduled cleanup of trashed notes");
    }
}
