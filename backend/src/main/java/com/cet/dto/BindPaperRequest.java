package com.cet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BindPaperRequest {
    @NotNull
    private Long bankId;
    @NotNull
    private Long audioPackId;

    @NotBlank
    private String name;

    @NotBlank
    private String level; // CET4/CET6

    @NotNull
    private Integer durationSec; // e.g. 7800 for CET4 130min
}
