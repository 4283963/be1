package com.supermarket.monitor.config;

import com.supermarket.monitor.entity.Sensor;
import com.supermarket.monitor.entity.ThresholdConfig;
import com.supermarket.monitor.repository.SensorRepository;
import com.supermarket.monitor.repository.ThresholdConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
@RequiredArgsConstructor
public class DataInitConfig {

    private final SensorRepository sensorRepository;
    private final ThresholdConfigRepository thresholdConfigRepository;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            if (sensorRepository.count() > 0) return;

            sensorRepository.save(Sensor.builder().sensorId("SENSOR-A1").areaName("A区-生鲜区").type("water_depth").threshold(new BigDecimal("5.00")).posX(new BigDecimal("0.15")).posY(new BigDecimal("0.25")).online(true).build());
            sensorRepository.save(Sensor.builder().sensorId("SENSOR-A2").areaName("A区-生鲜区").type("humidity").threshold(new BigDecimal("80.00")).posX(new BigDecimal("0.35")).posY(new BigDecimal("0.25")).online(true).build());
            sensorRepository.save(Sensor.builder().sensorId("SENSOR-A3").areaName("A区-冷藏区").type("water_depth").threshold(new BigDecimal("5.00")).posX(new BigDecimal("0.55")).posY(new BigDecimal("0.25")).online(true).build());
            sensorRepository.save(Sensor.builder().sensorId("SENSOR-A4").areaName("A区-冷藏区").type("humidity").threshold(new BigDecimal("80.00")).posX(new BigDecimal("0.75")).posY(new BigDecimal("0.25")).online(true).build());
            sensorRepository.save(Sensor.builder().sensorId("SENSOR-B1").areaName("B区-干货区").type("water_depth").threshold(new BigDecimal("5.00")).posX(new BigDecimal("0.15")).posY(new BigDecimal("0.65")).online(true).build());
            sensorRepository.save(Sensor.builder().sensorId("SENSOR-B2").areaName("B区-干货区").type("humidity").threshold(new BigDecimal("80.00")).posX(new BigDecimal("0.35")).posY(new BigDecimal("0.65")).online(true).build());
            sensorRepository.save(Sensor.builder().sensorId("SENSOR-B3").areaName("B区-仓储区").type("water_depth").threshold(new BigDecimal("5.00")).posX(new BigDecimal("0.55")).posY(new BigDecimal("0.65")).online(true).build());
            sensorRepository.save(Sensor.builder().sensorId("SENSOR-B4").areaName("B区-仓储区").type("humidity").threshold(new BigDecimal("80.00")).posX(new BigDecimal("0.75")).posY(new BigDecimal("0.65")).online(true).build());
            sensorRepository.save(Sensor.builder().sensorId("SENSOR-ENTRANCE").areaName("超市大门口").type("humidity").threshold(new BigDecimal("70.00")).posX(new BigDecimal("0.50")).posY(new BigDecimal("0.95")).online(true).build());

            thresholdConfigRepository.save(ThresholdConfig.builder().areaName("A区-生鲜区").waterLevelThreshold(new BigDecimal("5.00")).humidityThreshold(new BigDecimal("80.00")).build());
            thresholdConfigRepository.save(ThresholdConfig.builder().areaName("A区-冷藏区").waterLevelThreshold(new BigDecimal("5.00")).humidityThreshold(new BigDecimal("80.00")).build());
            thresholdConfigRepository.save(ThresholdConfig.builder().areaName("B区-干货区").waterLevelThreshold(new BigDecimal("5.00")).humidityThreshold(new BigDecimal("80.00")).build());
            thresholdConfigRepository.save(ThresholdConfig.builder().areaName("B区-仓储区").waterLevelThreshold(new BigDecimal("5.00")).humidityThreshold(new BigDecimal("80.00")).build());
            thresholdConfigRepository.save(ThresholdConfig.builder().areaName("超市大门口").waterLevelThreshold(new BigDecimal("3.00")).humidityThreshold(new BigDecimal("70.00")).build());
        };
    }
}
