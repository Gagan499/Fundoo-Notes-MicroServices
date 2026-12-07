package com.example.Analytices.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Analytices.entity.UserActivity;

public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

    Optional<UserActivity> findByUserId(Long userId);
    List<UserActivity> findAllByOrderByTotalOperationsDesc();
    
}
