package com.cet.dto;

import lombok.Data;

@Data
public class AttemptReportItem {
    private Long attemptId;
    private String username;
    private String paperName;
    private String mode;
    private String status;
    private String totalScore;
    private String submittedAt;
}
