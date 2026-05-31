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
public class WsSlipRiskDto {

    @JsonProperty("area_name")
    private String areaName;

    @JsonProperty("risk_level")
    private String riskLevel;

    @JsonProperty("humidity_trend")
    private BigDecimal humidityTrend;

    @JsonProperty("foot_traffic")
    private Integer footTraffic;

    @JsonProperty("weather_condition")
    private String weatherCondition;

    private String message;
    private String timestamp;
}
