package com.supermarket.monitor.controller;

import com.supermarket.monitor.dto.ApiResponse;
import com.supermarket.monitor.dto.SensorUpdateDto;
import com.supermarket.monitor.entity.Sensor;
import com.supermarket.monitor.repository.SensorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sensors")
@RequiredArgsConstructor
public class SensorController {

    private final SensorRepository sensorRepository;

    @GetMapping
    public ApiResponse<List<Sensor>> getAllSensors() {
        return ApiResponse.success(sensorRepository.findAll());
    }

    @PutMapping("/{id}")
    public ApiResponse<Sensor> updateSensor(@PathVariable Long id,
                                            @RequestBody SensorUpdateDto dto) {
        Sensor sensor = sensorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sensor not found: " + id));
        sensor.setAreaName(dto.getAreaName());
        sensor.setThreshold(dto.getThreshold());
        sensor.setPosX(dto.getX());
        sensor.setPosY(dto.getY());
        return ApiResponse.success(sensorRepository.save(sensor));
    }
}
