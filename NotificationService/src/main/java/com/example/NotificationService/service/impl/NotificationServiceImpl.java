package com.example.NotificationService.service.impl;

import com.example.NotificationService.dto.NotificationResponseDTO;
import com.example.NotificationService.event.NotePermanentDeleteEvent;
import com.example.NotificationService.event.NoteReminderEvent;
import com.example.NotificationService.event.NoteTrashedEvent;
import com.example.NotificationService.service.NotificationService;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;
    private final String senderAddress;

    public NotificationServiceImpl(
            JavaMailSender mailSender,
            @Value("${notification.mail.from}") String senderAddress) {
        this.mailSender = mailSender;
        this.senderAddress = senderAddress;
    }

    @Override
    public NotificationResponseDTO sendReminderNotification(NoteReminderEvent event) {
        if (!StringUtils.hasText(event.recipientEmail())) {
            throw new IllegalArgumentException("Reminder event has no recipient email");
        }

        String noteTitle = StringUtils.hasText(event.noteTitle()) ? event.noteTitle() : "your note";
        String subject = "Reminder: " + noteTitle;
        String body = "This is your reminder for \"" + noteTitle + "\". It was scheduled for "
                + event.reminderTime() + ".";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(event.recipientEmail());
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);

        log.info("Sent reminder notification {}", event.reminderId());
        return new NotificationResponseDTO(
                event.reminderId(),
                event.recipientEmail(),
                "sent",
                LocalDateTime.now());
    }

    @Override 
    public void sendPermanentDeleteNotification(NotePermanentDeleteEvent event) {
        if (!StringUtils.hasText(event.userId().toString())) {
            throw new IllegalArgumentException("Permanent delete event has no user ID");
        }

        String subject = "Note Permanently Deleted: " + event.noteTitle();
        String body = "Your note titled \"" + event.noteTitle() + "\" was permanently deleted on "
                + event.permanentlyDeletedAt() + ". It was in the trash for "
                + event.retentionDays() + " days.";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(event.recipientEmail()); 
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);

        log.info("Sent permanent delete notification for note {}", event.noteId());
    }

    @Override
    public void sendNoteTrashedNotification(NoteTrashedEvent event) {
        if (!StringUtils.hasText(event.recipientEmail())) {
            throw new IllegalArgumentException("Note-trashed event has no recipient email");
        }

        String noteTitle = StringUtils.hasText(event.noteTitle()) ? event.noteTitle() : "your note";
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(event.recipientEmail());
        message.setSubject("Note moved to trash: " + noteTitle);
        message.setText("Your note \"" + noteTitle + "\" was moved to trash on " + event.trashDate()
                + ". You can restore it from the trash before it is permanently deleted.");
        mailSender.send(message);

        log.info("Sent note-trashed notification for note {}", event.noteId());
    }
}
