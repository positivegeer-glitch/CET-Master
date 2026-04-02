package com.cet.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateBankRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String level; // CET4/CET6
    private String source;
}
