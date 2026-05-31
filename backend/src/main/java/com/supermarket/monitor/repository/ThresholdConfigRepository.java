package com.supermarket.monitor.repository;

import com.supermarket.monitor.entity.ThresholdConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ThresholdConfigRepository extends JpaRepository<ThresholdConfig, Long> {

    Optional<ThresholdConfig> findByAreaName(String areaName);
}
