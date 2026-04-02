package com.cet.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SelfScoreRequest {
    @NotNull
    @Min(0)
    @Max(213)
    private Integer subjectiveScore; // 0~213
}
