package com.supermarket.monitor.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorDataLatestDto {

    private String sensorId;
    private String areaName;

    @JsonProperty("water_level")
    private BigDecimal waterLevel;

    private BigDecimal humidity;
    private String status;
    private String timestamp;
}
