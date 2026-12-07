package com.example.Analytices.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor 
@Table(name = "user_activity")
public class UserActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Builder.Default
    private Long totalOperations=0L;
    @Builder.Default
    private Long createCount=0L;
    @Builder.Default
    private Long readCount=0L;
    @Builder.Default
    private Long updateCount=0L;
    @Builder.Default
    private Long deleteCount=0L;
    @Builder.Default
    private Long archiveCount=0L;
    @Builder.Default
    private Long trashCount=0L;

    private LocalDateTime lastActivityTimestamp;

}
