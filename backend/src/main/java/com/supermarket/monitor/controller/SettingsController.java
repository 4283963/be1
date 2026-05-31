package com.supermarket.monitor.controller;

import com.supermarket.monitor.dto.ApiResponse;
import com.supermarket.monitor.dto.ThresholdUpdateDto;
import com.supermarket.monitor.entity.ThresholdConfig;
import com.supermarket.monitor.repository.ThresholdConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settings/thresholds")
@RequiredArgsConstructor
public class SettingsController {

    private final ThresholdConfigRepository thresholdConfigRepository;

    @GetMapping
    public ApiResponse<List<ThresholdConfig>> getAllThresholds() {
        return ApiResponse.success(thresholdConfigRepository.findAll());
    }

    @PutMapping
    public ApiResponse<ThresholdConfig> updateThreshold(@RequestBody ThresholdUpdateDto dto) {
        ThresholdConfig config = thresholdConfigRepository.findByAreaName(dto.getAreaName())
                .orElse(ThresholdConfig.builder().areaName(dto.getAreaName()).build());
        config.setWaterLevelThreshold(dto.getWaterLevelThreshold());
        config.setHumidityThreshold(dto.getHumidityThreshold());
        return ApiResponse.success(thresholdConfigRepository.save(config));
    }
}
