package com.example.NotificationService.service;

import com.example.NotificationService.dto.NotificationResponseDTO;
import com.example.NotificationService.event.NotePermanentDeleteEvent;
import com.example.NotificationService.event.NoteReminderEvent;
import com.example.NotificationService.event.NoteTrashedEvent;

public interface NotificationService {
    NotificationResponseDTO sendReminderNotification(NoteReminderEvent event);
    void sendPermanentDeleteNotification(NotePermanentDeleteEvent event);
    void sendNoteTrashedNotification(NoteTrashedEvent event);
}
