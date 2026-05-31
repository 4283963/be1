package com.supermarket.monitor.controller;

import com.supermarket.monitor.dto.AlarmConfirmDto;
import com.supermarket.monitor.dto.ApiResponse;
import com.supermarket.monitor.entity.Alarm;
import com.supermarket.monitor.service.AlarmService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alarms")
@RequiredArgsConstructor
public class AlarmController {

    private final AlarmService alarmService;

    @GetMapping
    public ApiResponse<List<Alarm>> getAllAlarms(
            @RequestParam(required = false) String status) {
        if ("pending".equals(status)) {
            return ApiResponse.success(alarmService.getPendingAlarms());
        }
        return ApiResponse.success(alarmService.getAllAlarms());
    }

    @PutMapping("/{id}/confirm")
    public ApiResponse<Alarm> confirmAlarm(@PathVariable Long id,
                                           @RequestBody AlarmConfirmDto dto) {
        return ApiResponse.success(alarmService.confirmAlarm(id, dto));
    }
}
