package com.example.NotesService.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.NotesService.entity.Note;
import com.example.NotesService.event.NotePermanentDeleteEvent;
import com.example.NotesService.repository.NoteRepository;
import com.example.NotesService.service.impl.TrashServiceImpl;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

@ExtendWith(MockitoExtension.class)
class TrashServiceImplTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private KafkaTemplate<String, NotePermanentDeleteEvent> kafkaTemplate;

    @Test
    void expiredTrashEventIncludesTheStoredRecipientEmail() {
        LocalDateTime trashDate = LocalDateTime.now().minusDays(15);
        Note note = Note.builder()
                .noteId(7L)
                .userId(42L)
                .title("Note")
                .trashed(true)
                .trashDate(trashDate)
                .userEmail("user@example.com")
                .build();
        when(noteRepository.findByNoteIdAndUserId(7L, 42L)).thenReturn(Optional.of(note));
        when(kafkaTemplate.send(eq("trash-topic"), any(NotePermanentDeleteEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        TrashServiceImpl trashService = new TrashServiceImpl(noteRepository, kafkaTemplate, "trash-topic", 14);
        trashService.permanentlyDeleteTrashedNotes(7L, 42L);

        ArgumentCaptor<NotePermanentDeleteEvent> eventCaptor =
                ArgumentCaptor.forClass(NotePermanentDeleteEvent.class);
        verify(kafkaTemplate).send(eq("trash-topic"), eventCaptor.capture());
        assertEquals("user@example.com", eventCaptor.getValue().recipientEmail());
        verify(noteRepository).delete(note);
    }

    @Test
    void expiredTrashWithoutStoredEmailIsNotDeleted() {
        Note note = Note.builder()
                .noteId(7L)
                .userId(42L)
                .trashed(true)
                .trashDate(LocalDateTime.now().minusDays(15))
                .build();
        when(noteRepository.findByNoteIdAndUserId(7L, 42L)).thenReturn(Optional.of(note));
        TrashServiceImpl trashService = new TrashServiceImpl(noteRepository, kafkaTemplate, "trash-topic", 14);

        assertThrows(IllegalStateException.class, () -> trashService.permanentlyDeleteTrashedNotes(7L, 42L));

        verify(noteRepository, never()).delete(note);
    }
}
