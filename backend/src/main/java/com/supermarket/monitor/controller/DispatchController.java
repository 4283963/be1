package com.supermarket.monitor.controller;

import com.supermarket.monitor.dto.ApiResponse;
import com.supermarket.monitor.dto.DispatchStatusDto;
import com.supermarket.monitor.entity.Dispatch;
import com.supermarket.monitor.service.DispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dispatches")
@RequiredArgsConstructor
public class DispatchController {

    private final DispatchService dispatchService;

    @GetMapping
    public ApiResponse<List<Dispatch>> getAllDispatches() {
        return ApiResponse.success(dispatchService.getAllDispatches());
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Dispatch> updateStatus(@PathVariable Long id,
                                              @RequestBody DispatchStatusDto dto) {
        return ApiResponse.success(dispatchService.updateStatus(id, dto));
    }
}
