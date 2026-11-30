package com.example.NotificationService.config;

import com.example.NotificationService.event.NotePermanentDeleteEvent;
import com.example.NotificationService.event.NoteReminderEvent;
import com.example.NotificationService.event.NoteTrashedEvent;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public ConsumerFactory<String, NoteReminderEvent> reminderConsumerFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers,
            @Value("${spring.kafka.consumer.group-id}") String consumerGroup) {
        return new DefaultKafkaConsumerFactory<>(
                consumerProperties(bootstrapServers, consumerGroup),
                new StringDeserializer(),
                new JacksonJsonDeserializer<NoteReminderEvent>(NoteReminderEvent.class).ignoreTypeHeaders());
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, NoteReminderEvent> reminderKafkaListenerContainerFactory(
            ConsumerFactory<String, NoteReminderEvent> reminderConsumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, NoteReminderEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(reminderConsumerFactory);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);
        return factory;
    }

    @Bean
    public ConsumerFactory<String, NotePermanentDeleteEvent> trashConsumerFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers,
            @Value("${spring.kafka.consumer.group-id}") String consumerGroup) {
        return new DefaultKafkaConsumerFactory<>(
                consumerProperties(bootstrapServers, consumerGroup),
                new StringDeserializer(),
                new JacksonJsonDeserializer<NotePermanentDeleteEvent>(NotePermanentDeleteEvent.class)
                        .ignoreTypeHeaders());
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, NotePermanentDeleteEvent>
            permanentDeleteKafkaListenerContainerFactory(
                    ConsumerFactory<String, NotePermanentDeleteEvent> trashConsumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, NotePermanentDeleteEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(trashConsumerFactory);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);
        return factory;
    }

    @Bean
    public ConsumerFactory<String, NoteTrashedEvent> noteTrashedConsumerFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers,
            @Value("${spring.kafka.consumer.group-id}") String consumerGroup) {
        return new DefaultKafkaConsumerFactory<>(
                consumerProperties(bootstrapServers, consumerGroup),
                new StringDeserializer(),
                new JacksonJsonDeserializer<NoteTrashedEvent>(NoteTrashedEvent.class).ignoreTypeHeaders());
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, NoteTrashedEvent>
            noteTrashedKafkaListenerContainerFactory(
                    ConsumerFactory<String, NoteTrashedEvent> noteTrashedConsumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, NoteTrashedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(noteTrashedConsumerFactory);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);
        return factory;
    }

    private Map<String, Object> consumerProperties(String bootstrapServers, String consumerGroup) {
        Map<String, Object> properties = new HashMap<>();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroup);
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        return properties;
    }
}