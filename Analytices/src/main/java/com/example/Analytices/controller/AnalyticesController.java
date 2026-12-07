package com.example.Analytices.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Analytices.dto.ActiveUserResponse;
import com.example.Analytices.dto.ApiResponse;
import com.example.Analytices.service.AnalyticesService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor 
public class AnalyticesController {
    
    private final AnalyticesService analyticesService;
    
    @GetMapping 
    public ApiResponse<List<ActiveUserResponse>> getAllActivities(){
        List<ActiveUserResponse> activeUsers = analyticesService.getAllActivities();
        return new ApiResponse<>("Active users retrieved successfully", true, activeUsers, null);
    }
}