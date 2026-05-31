package com.supermarket.monitor.controller;

import com.supermarket.monitor.dto.ApiResponse;
import com.supermarket.monitor.dto.SensorDataLatestDto;
import com.supermarket.monitor.dto.SensorDataReportDto;
import com.supermarket.monitor.entity.SensorData;
import com.supermarket.monitor.service.SensorDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sensor-data")
@RequiredArgsConstructor
public class SensorDataController {

    private final SensorDataService sensorDataService;

    @PostMapping
    public ApiResponse<SensorData> reportData(@RequestBody SensorDataReportDto dto) {
        return ApiResponse.success(sensorDataService.receiveData(dto));
    }

    @GetMapping("/latest")
    public ApiResponse<List<SensorDataLatestDto>> getLatestData() {
        return ApiResponse.success(sensorDataService.getLatestData());
    }
}
