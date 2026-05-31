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
@Table(name = "alarms")
public class Alarm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sensorId;

    @Column(nullable = false)
    private String areaName;

    @Column(precision = 10, scale = 2)
    @JsonProperty("water_level")
    private BigDecimal waterLevel;

    @Column(precision = 10, scale = 2)
    private BigDecimal humidity;

    @Column(precision = 10, scale = 2)
    private BigDecimal threshold;

    @Builder.Default
    private String status = "pending";

    private String confirmedBy;

    private LocalDateTime confirmedAt;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
