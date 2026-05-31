package com.supermarket.monitor.service;

import com.supermarket.monitor.entity.BroadcastLog;
import com.supermarket.monitor.repository.BroadcastLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BroadcastService {

    private final BroadcastLogRepository broadcastLogRepository;
    private final WebSocketService webSocketService;

    @Transactional
    public BroadcastLog sendBroadcast(String type, String message, String level, String areaName) {
        BroadcastLog logEntry = BroadcastLog.builder()
                .type(type)
                .message(message)
                .level(level)
                .areaName(areaName)
                .build();
        BroadcastLog saved = broadcastLogRepository.save(logEntry);

        log.warn("[BROADCAST] [{}] {} - {}", level.toUpperCase(), areaName, message);
        webSocketService.sendBroadcast(saved);

        return saved;
    }

    public List<BroadcastLog> getRecentLogs() {
        return broadcastLogRepository.findTop20ByOrderByCreatedAtDesc();
    }
}
