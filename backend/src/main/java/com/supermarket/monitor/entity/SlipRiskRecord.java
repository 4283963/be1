package com.supermarket.monitor.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "slip_risk_records")
public class SlipRiskRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "area_name")
    @JsonProperty("area_name")
    private String areaName;

    @Column(precision = 10, scale = 2)
    @JsonProperty("humidity_trend")
    private BigDecimal humidityTrend;

    @Column(name = "foot_traffic")
    @JsonProperty("foot_traffic")
    private Integer footTraffic;

    @Column(name = "weather_condition")
    @JsonProperty("weather_condition")
    private String weatherCondition;

    @Column(name = "risk_level")
    @JsonProperty("risk_level")
    private String riskLevel;

    private String description;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
