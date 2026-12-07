package com.example.Analytices.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.example.Analytices.dto.UserActivityEvent;
import com.example.Analytices.service.AnalyticesService;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class UserActivityConsumer {
    private final AnalyticesService analyticsService;

    UserActivityConsumer(AnalyticesService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @KafkaListener(topics = "${app.kafka.topic.user-activity:user-activity}", groupId = "${spring.kafka.consumer.group-id:analytics-service}")
    
    public void consumeUserActivity(UserActivityEvent event) {
        log.info("Received user activity event: {}", event);
        analyticsService.processActivity(event);
        log.info(
                "Successfully processed activity for userId: {}",
                event.getUserId());
    }
}
