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
public class WsAlarmDto {

    private Long alarmId;
    private String sensorId;
    private String areaName;

    @JsonProperty("water_level")
    private BigDecimal waterLevel;

    private BigDecimal humidity;
    private Long dispatchId;
    private String timestamp;
}
