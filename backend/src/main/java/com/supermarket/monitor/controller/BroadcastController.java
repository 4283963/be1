package com.supermarket.monitor.controller;

import com.supermarket.monitor.dto.ApiResponse;
import com.supermarket.monitor.entity.BroadcastLog;
import com.supermarket.monitor.entity.SlipRiskRecord;
import com.supermarket.monitor.repository.BroadcastLogRepository;
import com.supermarket.monitor.repository.SlipRiskRecordRepository;
import com.supermarket.monitor.service.SlipRiskService;
import com.supermarket.monitor.service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BroadcastController {

    private final BroadcastLogRepository broadcastLogRepository;
    private final SlipRiskRecordRepository slipRiskRecordRepository;
    private final WeatherService weatherService;
    private final SlipRiskService slipRiskService;

    @GetMapping("/broadcast-logs")
    public ApiResponse<List<BroadcastLog>> getBroadcastLogs() {
        return ApiResponse.success(broadcastLogRepository.findTop20ByOrderByCreatedAtDesc());
    }

    @GetMapping("/slip-risk-records")
    public ApiResponse<List<SlipRiskRecord>> getSlipRiskRecords() {
        return ApiResponse.success(slipRiskRecordRepository.findTop20ByOrderByCreatedAtDesc());
    }

    @GetMapping("/weather-status")
    public ApiResponse<Map<String, Object>> getWeatherStatus() {
        Map<String, Object> data = new HashMap<>();
        data.put("weather", weatherService.getCurrentWeather());
        data.put("plumRainSeason", weatherService.isPlumRainSeason());
        data.put("rainyOrPlum", weatherService.isRainyOrPlumSeason());
        data.put("entranceFootTraffic", slipRiskService.getCurrentFootTraffic());
        data.put("entranceRiskActive", slipRiskService.isRiskActive());
        return ApiResponse.success(data);
    }
}
