package com.example.Analytices.service.Impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.Analytices.dto.ActiveUserResponse;
import com.example.Analytices.dto.UserActivityEvent;
import com.example.Analytices.entity.UserActivity;
import com.example.Analytices.repository.UserActivityRepository;
import com.example.Analytices.service.AnalyticesService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AnalyticesServiceImpl implements AnalyticesService {

    private final UserActivityRepository userActivityRepository;

    public AnalyticesServiceImpl(UserActivityRepository userActivityRepository) {
        this.userActivityRepository = userActivityRepository;
    }

    @Override
    @Transactional
    public void processActivity(UserActivityEvent event) {
        log.info("processing the user activity event : {}", event.getUserId());

        if (event.getUserId() == null || event == null || event.getEventType() == null) {
            throw new IllegalArgumentException("Invalid activity event data");
        }
        UserActivity userActivity = userActivityRepository.findById(event.getUserId())
                .orElseGet(() -> UserActivity.builder()
                        .userId(event.getUserId())
                        .totalOperations(0L)
                        .createCount(0L)
                        .updateCount(0L)
                        .deleteCount(0L)
                        .archiveCount(0L)
                        .trashCount(0L)
                        .build());

        switch (event.getEventType()) {
            case "NOTE_CREATED":
                userActivity.setCreateCount(userActivity.getCreateCount() + 1);
                break;
            case "NOTE_UPDATED":
                userActivity.setUpdateCount(userActivity.getUpdateCount() + 1);
                break;
            case "NOTE_DELETED":
                userActivity.setDeleteCount(userActivity.getDeleteCount() + 1);
                break;
            case "NOTE_ARCHIVED":
                userActivity.setArchiveCount(userActivity.getArchiveCount() + 1);
                break;
            case "NOTE_TRASHED":
                userActivity.setTrashCount(userActivity.getTrashCount() + 1);
                break;
            case "NOTE_READ":
                userActivity.setReadCount(userActivity.getReadCount()+1);
            default:
                log.warn("Unknown activity event: {}", event.getEventType());
                return;
        }
        userActivity.setTotalOperations(userActivity.getTotalOperations() + 1);
        userActivity.setLastActivityTimestamp(
                event.getTimestamp() != null ? event.getTimestamp() : java.time.LocalDateTime.now());
        userActivityRepository.save(userActivity);
        log.info("Activity updated for userId: {}",
                event.getUserId());
    }

    @Override
    @Transactional 
    public List<ActiveUserResponse> getAllActivities() {
        List<UserActivity> userActivities = userActivityRepository.findAllByOrderByTotalOperationsDesc();
        return userActivities.stream()
                .map(userActivity -> ActiveUserResponse.builder()
                        .userId(userActivity.getUserId())
                        .totalOperations(userActivity.getTotalOperations())
                        .createCount(userActivity.getCreateCount())
                        .updateCount(userActivity.getUpdateCount())
                        .deleteCount(userActivity.getDeleteCount())
                        .archiveCount(userActivity.getArchiveCount())
                        .trashCount(userActivity.getTrashCount())
                        .restoreCount(userActivity.getReadCount())
                        .lastActivity(userActivity.getLastActivityTimestamp())
                        .build())
                .toList();
    }
}

