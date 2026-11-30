package com.example.NotificationService.event;

import java.time.LocalDateTime;

public record NoteTrashedEvent(
        Long noteId,
        Long userId,
        String noteTitle,
        String recipientEmail,
        LocalDateTime trashDate
) {}
