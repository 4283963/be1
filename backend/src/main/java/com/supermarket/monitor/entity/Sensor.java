package com.supermarket.monitor.entity;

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
@Table(name = "sensors")
public class Sensor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String sensorId;

    @Column(nullable = false)
    private String areaName;

    @Column(nullable = false)
    private String type;

    @Column(precision = 10, scale = 2)
    private BigDecimal threshold;

    @Column(precision = 5, scale = 2)
    private BigDecimal posX;

    @Column(precision = 5, scale = 2)
    private BigDecimal posY;

    @Builder.Default
    private Boolean online = true;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
