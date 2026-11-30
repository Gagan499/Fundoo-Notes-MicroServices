package com.example.NotificationService.listener;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.NotificationService.event.NotePermanentDeleteEvent;
import com.example.NotificationService.service.NotificationService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class NotePermanentDeleteListener {

    private final NotificationService notificationService;

    public NotePermanentDeleteListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(
            topics = "${notification.kafka.trash-topic}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "permanentDeleteKafkaListenerContainerFactory"
    )
    public void consume(NotePermanentDeleteEvent event) {
        log.info("========== PERMANENT DELETE RECEIVED ==========");
        log.info("Note ID: {}", event.noteId());

        try {
            notificationService.sendPermanentDeleteNotification(event);
            log.info("Permanent-delete notification sent for note {}", event.noteId() + " to user " + event.recipientEmail());
        } catch (Exception exception) {
            log.error("Failed to send permanent-delete notification for note {}", event.noteId(), exception);
            throw exception;
        }
    }
}
