package com.example.NotesService.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;


@Configuration 
public class KafkaTopicConfig {
    
    @Bean
    public NewTopic reminderTopic(@Value("${notes.reminders.topic}") String topicName) {
        return TopicBuilder.name(topicName)
        .partitions(1)
        .replicas(1)
        .build();
    }

    @Bean
    public NewTopic trashDeleteTopic(@Value("${notes.trash.topic}") String topicName) {
        return TopicBuilder.name(topicName)
        .partitions(1)
        .replicas(1)
        .build();
    }

    @Bean
    public NewTopic noteTrashedTopic(@Value("${notes.trash.notification-topic}") String topicName) {
        return TopicBuilder.name(topicName)
        .partitions(1)
        .replicas(1)
        .build();
    }
}
