package com.supermarket.monitor.service;

import com.supermarket.monitor.dto.AlarmConfirmDto;
import com.supermarket.monitor.entity.Alarm;
import com.supermarket.monitor.repository.AlarmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlarmService {

    private final AlarmRepository alarmRepository;

    public List<Alarm> getAllAlarms() {
        return alarmRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Alarm> getPendingAlarms() {
        return alarmRepository.findByStatusOrderByCreatedAtDesc("pending");
    }

    @Transactional
    public Alarm confirmAlarm(Long id, AlarmConfirmDto dto) {
        Alarm alarm = alarmRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alarm not found: " + id));
        alarm.setStatus("confirmed");
        alarm.setConfirmedBy(dto.getConfirmedBy());
        alarm.setConfirmedAt(LocalDateTime.now());
        return alarmRepository.save(alarm);
    }
}
