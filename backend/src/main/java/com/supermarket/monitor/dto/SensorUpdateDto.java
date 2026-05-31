package com.supermarket.monitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorUpdateDto {

    private String areaName;
    private BigDecimal threshold;
    private BigDecimal x;
    private BigDecimal y;
}
