package com.supermarket.monitor.repository;

import com.supermarket.monitor.entity.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    List<SensorData> findBySensorIdOrderByReportedAtDesc(String sensorId);

    List<SensorData> findTop20ByOrderByReportedAtDesc();
}
