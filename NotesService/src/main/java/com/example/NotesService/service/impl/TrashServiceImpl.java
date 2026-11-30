package com.example.NotesService.service.impl;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutionException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.util.StringUtils;

import com.example.NotesService.entity.Note;
import com.example.NotesService.event.NotePermanentDeleteEvent;
import com.example.NotesService.repository.NoteRepository;
import com.example.NotesService.service.TrashService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j 
@Service
public class TrashServiceImpl implements TrashService {
    private final NoteRepository noteRepository;
    private final KafkaTemplate<String, NotePermanentDeleteEvent> trashKafkaTemplate;
    private final String trashTopic;
    private final int retentionDays;

    public TrashServiceImpl(
            NoteRepository noteRepository,
            KafkaTemplate<String, NotePermanentDeleteEvent> trashKafkaTemplate,
            @Value("${notes.trash.topic}") String trashTopic,
            @Value("${notes.trash.retention-days}") int retentionDays) 
    {
        this.noteRepository = noteRepository;
        this.trashKafkaTemplate = trashKafkaTemplate;
        this.trashTopic = trashTopic;
        this.retentionDays = retentionDays;
    }

    @Override
    @Transactional
    public void permanentlyDeleteTrashedNotes(Long noteId, Long userId) {
        log.info("Checking for notes to permanently delete for userId: {} and noteId: {}", userId, noteId);
        Note note = noteRepository.findByNoteIdAndUserId(noteId, userId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        if (!note.isTrashed()) {
            throw new RuntimeException("Note is not in trash");
        }

        LocalDateTime trashDate = note.getTrashDate();
        LocalDateTime now = LocalDateTime.now();
        // LocalDateTime cutoff = now.minusDays(retentionDays);
        if (trashDate != null && trashDate.plusDays(retentionDays).isBefore(now)) {
            if (!StringUtils.hasText(note.getUserEmail())) {
                throw new IllegalStateException("Trashed note has no recipient email for cleanup notification");
            }
            NotePermanentDeleteEvent event = new NotePermanentDeleteEvent(
                    note.getNoteId(),
                    note.getUserId(),
                    note.getTitle(),
                    note.getUserEmail(),
                    trashDate,
                    now,
                    retentionDays
            );
            try{
                log.info("Sending NotePermanentDeleteEvent to Kafka for noteId: {} and userId: {}", noteId, userId);
                trashKafkaTemplate.send(trashTopic, event).get();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while sending cleanup event to Kafka", exception);
            } catch (ExecutionException exception) {
                throw new IllegalStateException("Failed to send cleanup event to Kafka", exception.getCause());
            }
            noteRepository.delete(note);
            log.info("Note permanently deleted for noteId: {} and userId: {}", noteId, userId);
        }
    }
}
