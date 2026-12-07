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
public class ActiveUserResponse {
    private Long userId;
    private Long totalOperations;
    private Long createCount;
    private Long updateCount;
    private Long deleteCount;
    private Long archiveCount;
    private Long trashCount;
    private Long restoreCount;
    private LocalDateTime lastActivity;
}
