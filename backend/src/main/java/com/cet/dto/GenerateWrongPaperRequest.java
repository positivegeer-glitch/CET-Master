package com.cet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class GenerateWrongPaperRequest {
    @NotNull
    private Long basePaperId;
    private String name;
    private List<String> selectedTypes;
}
