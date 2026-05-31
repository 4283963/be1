package com.supermarket.monitor.service;

import com.supermarket.monitor.dto.DispatchStatusDto;
import com.supermarket.monitor.entity.Dispatch;
import com.supermarket.monitor.repository.DispatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DispatchService {

    private final DispatchRepository dispatchRepository;

    public List<Dispatch> getAllDispatches() {
        return dispatchRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public Dispatch updateStatus(Long id, DispatchStatusDto dto) {
        Dispatch dispatch = dispatchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dispatch not found: " + id));
        dispatch.setStatus(dto.getStatus());
        dispatch.setRemark(dto.getRemark());

        if ("processing".equals(dto.getStatus()) && dispatch.getStartedAt() == null) {
            dispatch.setStartedAt(LocalDateTime.now());
        }
        if ("completed".equals(dto.getStatus())) {
            dispatch.setCompletedAt(LocalDateTime.now());
        }

        return dispatchRepository.save(dispatch);
    }
}
