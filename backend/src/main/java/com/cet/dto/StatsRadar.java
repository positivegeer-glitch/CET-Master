package com.cet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatsRadar {
    private double listening;
    private double reading;
    private double writing;
    private double translation;
}
