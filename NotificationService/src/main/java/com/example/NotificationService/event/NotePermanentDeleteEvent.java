package com.example.NotificationService.event;

import java.time.LocalDateTime;

public record NotePermanentDeleteEvent(
        Long noteId,
        Long userId,
        String noteTitle,
        String recipientEmail,
        LocalDateTime trashDate,
        LocalDateTime permanentlyDeletedAt,
        int retentionDays
) {}
