package com.example.NotesService.repository;

import com.example.NotesService.entity.Note;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByUserId(Long userId);

    List<Note> findByUserIdAndArchivedTrueAndTrashedFalse(Long userId);

    Optional<Note> findByNoteIdAndUserId(Long noteId, Long userId);

    @Query("SELECT n FROM Note n WHERE n.trashed = true AND n.trashDate < :cutoff")
    List<Note> findExpiredTrashedNotes(@Param("cutoff") LocalDateTime cutoff);
}
