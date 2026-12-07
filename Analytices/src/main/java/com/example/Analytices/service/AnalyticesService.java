package com.example.Analytices.service;

import java.util.List;

import com.example.Analytices.dto.ActiveUserResponse;
import com.example.Analytices.dto.UserActivityEvent;

public interface AnalyticesService {
    void processActivity(UserActivityEvent event);
    List<ActiveUserResponse> getAllActivities();
}