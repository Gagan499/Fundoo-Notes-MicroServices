package com.example.Analytices.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Analytices.entity.EventActivity;

public interface EventyActivityRepository extends JpaRepository<EventActivity, Long> {
    
}