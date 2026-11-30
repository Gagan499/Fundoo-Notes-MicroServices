package com.example.NotesService.service.impl;

import com.example.NotesService.dto.NoteRequestDTO;
import com.example.NotesService.dto.NoteResponseDTO;
import com.example.NotesService.entity.Note;
import com.example.NotesService.event.NoteTrashedEvent;
import com.example.NotesService.exception.AlreadyNoteIsTrashed;
import com.example.NotesService.exception.EmptyNoteException;
import com.example.NotesService.exception.NoteNotFoundByIdException;
import com.example.NotesService.exception.TitleNotEmptyOrNull;
import com.example.NotesService.repository.NoteRepository;
import com.example.NotesService.service.NoteService;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final KafkaTemplate<String, NoteTrashedEvent> trashNotificationKafkaTemplate;
    private final String trashNotificationTopic;

    public NoteServiceImpl(
            NoteRepository noteRepository,
            KafkaTemplate<String, NoteTrashedEvent> trashNotificationKafkaTemplate,
            @Value("${notes.trash.notification-topic}") String trashNotificationTopic) {
        this.noteRepository = noteRepository;
        this.trashNotificationKafkaTemplate = trashNotificationKafkaTemplate;
        this.trashNotificationTopic = trashNotificationTopic;
    }

    @Override
    public NoteResponseDTO createNote(NoteRequestDTO request, Long userId) {
        if (!StringUtils.hasText(request.getTitle()) && !StringUtils.hasText(request.getContent())) {
            throw new EmptyNoteException("Title and content cannot both be blank");
        }

        String title = request.getTitle();
        if (!StringUtils.hasText(title)) {
            String[] words = request.getContent().trim().split("\\s+");
            title = String.join(" ", Arrays.copyOf(words, Math.min(4, words.length)));
        }

        Note note = Note.builder()
                .title(title)
                .content(request.getContent())
                .color(StringUtils.hasText(request.getColor()) ? request.getColor() : "white")
                .userId(userId)
                .build();
        return toResponse(noteRepository.save(note));
    }

    @Override
    public List<NoteResponseDTO> getAllNotesByUserId(Long userId) {
        return noteRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    @Override
    public List<NoteResponseDTO> getArchivedNotesByUserId(Long userId) {
        return noteRepository.findByUserIdAndArchivedTrueAndTrashedFalse(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public NoteResponseDTO getNoteById(Long noteId, Long userId) {
        Note note = findOwnedNote(noteId, userId);
        if (note.isTrashed()) {
            throw new AlreadyNoteIsTrashed("This note is in the trash");
        }
        return toResponse(note);
    }

    @Override
    @Transactional
    public NoteResponseDTO editNote(NoteRequestDTO request, Long noteId, Long userId) {
        Note note = findOwnedNote(noteId, userId);
        if (request.getTitle() != null) {
            if (!StringUtils.hasText(request.getTitle())) {
                throw new TitleNotEmptyOrNull("Title cannot be blank");
            }
            note.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            note.setContent(request.getContent());
        }
        if (request.getColor() != null) {
            note.setColor(request.getColor());
        }
        return toResponse(noteRepository.save(note));
    }

    @Override
    @Transactional
    public boolean toggleTrash(Long noteId, Long userId, String userEmail) {
        Note note = findOwnedNote(noteId, userId);
        boolean wasTrashed = note.isTrashed();
        if (wasTrashed) {
            note.setTrashDate(null);
            note.setUserEmail(null);
        } else {
            note.setTrashDate(java.time.LocalDateTime.now());
            note.setUserEmail(userEmail);
        }
        note.setTrashed(!wasTrashed);
        Note savedNote = noteRepository.save(note);
        if (!wasTrashed) {
            publishTrashNotification(savedNote);
        }
        return savedNote.isTrashed();
    }

    @Override
    @Transactional
    public boolean toggleArchive(Long noteId, Long userId) {
        Note note = findOwnedNote(noteId, userId);
        note.setArchived(!note.isArchived());
        noteRepository.save(note);
        return note.isArchived();
    }

    @Override
    public void deleteNoteById(Long noteId, Long userId) {
        noteRepository.delete(findOwnedNote(noteId, userId));
    }

    private Note findOwnedNote(Long noteId, Long userId) {
        return noteRepository.findByNoteIdAndUserId(noteId, userId)
                .orElseThrow(() -> new NoteNotFoundByIdException("Note not found"));
    }

    private void publishTrashNotification(Note note) {
        NoteTrashedEvent event = new NoteTrashedEvent(
                note.getNoteId(),
                note.getUserId(),
                note.getTitle(),
                note.getUserEmail(),
                note.getTrashDate());
        try {
            trashNotificationKafkaTemplate
                    .send(trashNotificationTopic, note.getNoteId().toString(), event)
                    .get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing note-trashed notification", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException(
                    "Could not publish note-trashed notification", exception.getCause());
        }
    }

    private NoteResponseDTO toResponse(Note note) {
        return new NoteResponseDTO(
                note.getNoteId(),
                note.getTitle(),
                note.getContent(),
                note.getColor(),
                note.isArchived(),
                note.isTrashed(),
                note.getTrashDate(),
                note.getCreatedAt(),
                note.getUpdatedAt());
    }
}
