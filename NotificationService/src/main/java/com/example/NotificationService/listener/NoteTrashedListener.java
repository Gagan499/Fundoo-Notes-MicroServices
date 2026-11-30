package com.example.NotificationService.listener;

import com.example.NotificationService.event.NoteTrashedEvent;
import com.example.NotificationService.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NoteTrashedListener {

    private final NotificationService notificationService;

    public NoteTrashedListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(
            topics = "${notification.kafka.trash-notification-topic}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "noteTrashedKafkaListenerContainerFactory")
    public void consume(NoteTrashedEvent event) {
        try {
            notificationService.sendNoteTrashedNotification(event);
            log.info("Trash notification sent for note {}", event.noteId());
        } catch (Exception exception) {
            log.error("Failed to send trash notification for note {}", event.noteId(), exception);
            throw exception;
        }
    }
}
