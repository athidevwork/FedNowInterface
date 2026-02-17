package com.example.fednow.repository;

import com.example.fednow.entity.HealthCheckStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthCheckRepository extends JpaRepository<HealthCheckStatus, Long> {
}
