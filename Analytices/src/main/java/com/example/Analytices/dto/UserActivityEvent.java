package com.example.Analytices.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder 
@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor 
public class UserActivityEvent {
    private Long eventId;
    private Long userId;
    private String eventType;
    private Long noteId;
    private LocalDateTime timestamp;
}
