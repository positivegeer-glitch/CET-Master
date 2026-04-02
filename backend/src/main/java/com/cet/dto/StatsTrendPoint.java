package com.cet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatsTrendPoint {
    private Long attemptId;
    private String date;
    private String totalScore;
}
