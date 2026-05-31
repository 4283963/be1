package com.supermarket.monitor.simulator;

import com.supermarket.monitor.dto.SensorDataReportDto;
import com.supermarket.monitor.service.SensorDataService;
import com.supermarket.monitor.service.SlipRiskService;
import com.supermarket.monitor.service.WeatherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
public class SensorSimulator {

    private final SensorDataService sensorDataService;
    private final SlipRiskService slipRiskService;
    private final WeatherService weatherService;
    private final Random random = new Random();

    private static final List<String> SENSOR_IDS = List.of(
            "SENSOR-A1", "SENSOR-A2", "SENSOR-A3", "SENSOR-A4",
            "SENSOR-B1", "SENSOR-B2", "SENSOR-B3", "SENSOR-B4",
            "SENSOR-ENTRANCE"
    );

    private BigDecimal entranceHumidity = new BigDecimal("55");

    @Scheduled(fixedRate = 2000)
    public void simulate() {
        List<String> weightedSensors = new ArrayList<>(SENSOR_IDS);
        if (random.nextDouble() < 0.6) {
            weightedSensors.add("SENSOR-ENTRANCE");
            weightedSensors.add("SENSOR-ENTRANCE");
            weightedSensors.add("SENSOR-ENTRANCE");
        }
        String sensorId = weightedSensors.get(random.nextInt(weightedSensors.size()));
        boolean isWaterSensor = sensorId.contains("1") || sensorId.contains("3");
        boolean isEntrance = "SENSOR-ENTRANCE".equals(sensorId);

        BigDecimal waterLevel;
        BigDecimal humidity;

        if (isEntrance) {
            waterLevel = randomValue(0, 2, false);
            boolean rainy = weatherService.isRainyOrPlumSeason();

            if (rainy) {
                entranceHumidity = entranceHumidity.add(BigDecimal.valueOf(random.nextDouble() * 3));
                if (entranceHumidity.compareTo(new BigDecimal("90")) > 0) {
                    entranceHumidity = new BigDecimal("90");
                }
            } else {
                entranceHumidity = entranceHumidity.subtract(BigDecimal.valueOf(random.nextDouble() * 2));
                if (entranceHumidity.compareTo(new BigDecimal("50")) < 0) {
                    entranceHumidity = new BigDecimal("50");
                }
            }
            humidity = entranceHumidity.setScale(2, RoundingMode.HALF_UP);
            slipRiskService.processEntranceSensorData(humidity);
        } else {
            waterLevel = isWaterSensor
                    ? randomValue(0, 8, random.nextDouble() < 0.15)
                    : randomValue(0, 3, false);
            humidity = !isWaterSensor
                    ? randomValue(40, 95, random.nextDouble() < 0.15)
                    : randomValue(40, 70, false);
        }

        SensorDataReportDto dto = SensorDataReportDto.builder()
                .sensorId(sensorId)
                .waterLevel(waterLevel)
                .humidity(humidity)
                .timestamp(System.currentTimeMillis())
                .build();

        sensorDataService.receiveData(dto);
        log.info("Simulated data from {}: waterLevel={}, humidity={}", sensorId, waterLevel, humidity);
    }

    @Scheduled(fixedRate = 60000)
    public void resetTraffic() {
        slipRiskService.resetFootTraffic();
        log.info("Foot traffic counter reset");
    }

    private BigDecimal randomValue(double min, double max, boolean exceedThreshold) {
        if (exceedThreshold) {
            double value = max + random.nextDouble() * (max * 0.3);
            return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
        }
        double value = min + random.nextDouble() * (max - min);
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
