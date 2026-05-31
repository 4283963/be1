package com.supermarket.monitor.service;

import com.supermarket.monitor.dto.WsSlipRiskDto;
import com.supermarket.monitor.entity.SensorData;
import com.supermarket.monitor.entity.SlipRiskRecord;
import com.supermarket.monitor.repository.SensorDataRepository;
import com.supermarket.monitor.repository.SlipRiskRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class SlipRiskService {

    private final WeatherService weatherService;
    private final BroadcastService broadcastService;
    private final WebSocketService webSocketService;
    private final SensorDataRepository sensorDataRepository;
    private final SlipRiskRecordRepository slipRiskRecordRepository;

    private static final String ENTRANCE_SENSOR = "SENSOR-ENTRANCE";
    private static final int MAX_HISTORY = 5;
    private static final BigDecimal HIGH_HUMIDITY_THRESHOLD = new BigDecimal("60");
    private static final int HIGH_TRAFFIC_THRESHOLD = 3;

    private final Deque<BigDecimal> humidityHistory = new LinkedList<>();
    private final Map<String, Integer> footTrafficCounter = new ConcurrentHashMap<>();
    private boolean riskActive = false;
    private LocalDateTime lastBroadcastTime = null;

    public void processEntranceSensorData(BigDecimal humidity) {
        humidityHistory.offer(humidity);
        if (humidityHistory.size() > MAX_HISTORY) {
            humidityHistory.poll();
        }

        footTrafficCounter.merge(ENTRANCE_SENSOR, 1, Integer::sum);

        evaluateSlipRisk();
    }

    public int getCurrentFootTraffic() {
        return footTrafficCounter.getOrDefault(ENTRANCE_SENSOR, 0);
    }

    public void resetFootTraffic() {
        footTrafficCounter.clear();
    }

    public boolean isRiskActive() {
        return riskActive;
    }

    private void evaluateSlipRisk() {
        if (humidityHistory.size() < 5) return;

        boolean weatherRisk = weatherService.isRainyOrPlumSeason();
        if (!weatherRisk) {
            riskActive = false;
            return;
        }

        BigDecimal humidityTrend = calculateHumidityTrend();
        int footTraffic = getCurrentFootTraffic();

        boolean humidityRising = humidityTrend.compareTo(BigDecimal.ZERO) > 0
                && humidityHistory.getLast().compareTo(HIGH_HUMIDITY_THRESHOLD) > 0;
        boolean highTraffic = footTraffic >= HIGH_TRAFFIC_THRESHOLD;

        if (humidityRising && highTraffic) {
            if (!riskActive || shouldBroadcastAgain()) {
                triggerSlipRiskWarning(humidityTrend, footTraffic);
            }
            riskActive = true;
        } else {
            riskActive = false;
        }
    }

    private BigDecimal calculateHumidityTrend() {
        if (humidityHistory.size() < 2) return BigDecimal.ZERO;

        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal prev = null;
        for (BigDecimal h : humidityHistory) {
            if (prev != null) {
                sum = sum.add(h.subtract(prev));
            }
            prev = h;
        }
        return sum.divide(BigDecimal.valueOf(humidityHistory.size() - 1), 2, BigDecimal.ROUND_HALF_UP);
    }

    private boolean shouldBroadcastAgain() {
        if (lastBroadcastTime == null) return true;
        return java.time.Duration.between(lastBroadcastTime, LocalDateTime.now()).toMinutes() >= 2;
    }

    private void triggerSlipRiskWarning(BigDecimal humidityTrend, int footTraffic) {
        lastBroadcastTime = LocalDateTime.now();
        String weather = weatherService.getCurrentWeather();

        SlipRiskRecord record = SlipRiskRecord.builder()
                .areaName("超市大门口")
                .humidityTrend(humidityTrend)
                .footTraffic(footTraffic)
                .weatherCondition(weather)
                .riskLevel("high")
                .description("检测到：" + weather + "+湿度持续上升+高人流")
                .build();
        slipRiskRecordRepository.save(record);

        String msg = String.format("【滑倒风险预警】%s：湿度上升趋势%.1f%%，踩踏频次%d次，请立即铺设防滑地毯！",
                "超市大门口", humidityTrend.doubleValue(), footTraffic);

        broadcastService.sendBroadcast("SLIP_RISK", msg, "warning", "超市大门口");

        WsSlipRiskDto dto = WsSlipRiskDto.builder()
                .areaName("超市大门口")
                .riskLevel("high")
                .humidityTrend(humidityTrend)
                .footTraffic(footTraffic)
                .weatherCondition(weather)
                .message(msg)
                .timestamp(LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                .build();
        webSocketService.sendSlipRisk(dto);

        log.warn("Slip risk triggered: weather={}, trend={}, traffic={}", weather, humidityTrend, footTraffic);
    }
}
