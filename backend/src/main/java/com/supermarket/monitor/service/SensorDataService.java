package com.supermarket.monitor.service;

import com.supermarket.monitor.dto.*;
import com.supermarket.monitor.entity.*;
import com.supermarket.monitor.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SensorDataService {

    private final SensorDataRepository sensorDataRepository;
    private final SensorRepository sensorRepository;
    private final ThresholdConfigRepository thresholdConfigRepository;
    private final AlarmRepository alarmRepository;
    private final DispatchRepository dispatchRepository;
    private final WebSocketService webSocketService;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Transactional
    public SensorData receiveData(SensorDataReportDto dto) {
        SensorData data = SensorData.builder()
                .sensorId(dto.getSensorId())
                .waterLevel(dto.getWaterLevel())
                .humidity(dto.getHumidity())
                .reportedAt(dto.getTimestamp() != null
                        ? LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(dto.getTimestamp()),
                        java.time.ZoneId.systemDefault())
                        : LocalDateTime.now())
                .build();
        SensorData saved = sensorDataRepository.save(data);

        Optional<Sensor> sensorOpt = sensorRepository.findBySensorId(dto.getSensorId());
        String areaName = sensorOpt.map(Sensor::getAreaName).orElse("未知区域");

        String status = "normal";
        if (sensorOpt.isPresent()) {
            Sensor sensor = sensorOpt.get();
            Optional<ThresholdConfig> thresholdOpt = thresholdConfigRepository.findByAreaName(sensor.getAreaName());
            if (thresholdOpt.isPresent()) {
                ThresholdConfig tc = thresholdOpt.get();
                boolean waterExceeded = dto.getWaterLevel() != null
                        && dto.getWaterLevel().compareTo(tc.getWaterLevelThreshold()) > 0;
                boolean humidityExceeded = dto.getHumidity() != null
                        && dto.getHumidity().compareTo(tc.getHumidityThreshold()) > 0;

                if (waterExceeded || humidityExceeded) {
                    status = "alarm";
                } else if ((dto.getWaterLevel() != null && dto.getWaterLevel().compareTo(tc.getWaterLevelThreshold().multiply(new BigDecimal("0.8"))) > 0)
                        || (dto.getHumidity() != null && dto.getHumidity().compareTo(tc.getHumidityThreshold().multiply(new BigDecimal("0.8"))) > 0)) {
                    status = "warning";
                }
            }
        }

        SensorDataLatestDto latestDto = SensorDataLatestDto.builder()
                .sensorId(dto.getSensorId())
                .areaName(areaName)
                .waterLevel(dto.getWaterLevel())
                .humidity(dto.getHumidity())
                .status(status)
                .timestamp(saved.getReportedAt().format(FMT))
                .build();
        webSocketService.sendSensorData(latestDto);

        if ("alarm".equals(status)) {
            Sensor sensor = sensorOpt.get();
            ThresholdConfig tc = thresholdConfigRepository.findByAreaName(sensor.getAreaName()).orElseThrow();

            Alarm alarm = Alarm.builder()
                    .sensorId(dto.getSensorId())
                    .areaName(sensor.getAreaName())
                    .waterLevel(dto.getWaterLevel())
                    .humidity(dto.getHumidity())
                    .threshold(dto.getWaterLevel() != null && dto.getWaterLevel().compareTo(tc.getWaterLevelThreshold()) > 0
                            ? tc.getWaterLevelThreshold()
                            : tc.getHumidityThreshold())
                    .build();
            Alarm savedAlarm = alarmRepository.save(alarm);

            Dispatch dispatch = Dispatch.builder()
                    .alarmId(savedAlarm.getId())
                    .areaName(sensor.getAreaName())
                    .build();
            Dispatch savedDispatch = dispatchRepository.save(dispatch);

            WsAlarmDto alarmDto = WsAlarmDto.builder()
                    .alarmId(savedAlarm.getId())
                    .sensorId(dto.getSensorId())
                    .areaName(sensor.getAreaName())
                    .waterLevel(dto.getWaterLevel())
                    .humidity(dto.getHumidity())
                    .dispatchId(savedDispatch.getId())
                    .timestamp(savedAlarm.getCreatedAt().format(FMT))
                    .build();
            webSocketService.sendAlarm(alarmDto);
            webSocketService.sendDispatch(savedDispatch);
        }

        return saved;
    }

    public List<SensorDataLatestDto> getLatestData() {
        List<Sensor> sensors = sensorRepository.findAll();
        List<SensorDataLatestDto> result = new ArrayList<>();

        Map<String, ThresholdConfig> thresholdMap = thresholdConfigRepository.findAll().stream()
                .collect(Collectors.toMap(ThresholdConfig::getAreaName, tc -> tc));

        for (Sensor sensor : sensors) {
            List<SensorData> dataList = sensorDataRepository.findBySensorIdOrderByReportedAtDesc(sensor.getSensorId());
            if (dataList.isEmpty()) continue;

            SensorData latest = dataList.get(0);
            ThresholdConfig tc = thresholdMap.get(sensor.getAreaName());

            String status = "normal";
            if (tc != null) {
                boolean waterExceeded = latest.getWaterLevel() != null
                        && latest.getWaterLevel().compareTo(tc.getWaterLevelThreshold()) > 0;
                boolean humidityExceeded = latest.getHumidity() != null
                        && latest.getHumidity().compareTo(tc.getHumidityThreshold()) > 0;

                if (waterExceeded || humidityExceeded) {
                    status = "alarm";
                } else if ((latest.getWaterLevel() != null && latest.getWaterLevel().compareTo(tc.getWaterLevelThreshold().multiply(new BigDecimal("0.8"))) > 0)
                        || (latest.getHumidity() != null && latest.getHumidity().compareTo(tc.getHumidityThreshold().multiply(new BigDecimal("0.8"))) > 0)) {
                    status = "warning";
                }
            }

            result.add(SensorDataLatestDto.builder()
                    .sensorId(sensor.getSensorId())
                    .areaName(sensor.getAreaName())
                    .waterLevel(latest.getWaterLevel())
                    .humidity(latest.getHumidity())
                    .status(status)
                    .timestamp(latest.getReportedAt().format(FMT))
                    .build());
        }

        return result;
    }
}
