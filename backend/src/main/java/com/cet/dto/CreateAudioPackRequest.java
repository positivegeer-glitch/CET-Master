package com.cet.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateAudioPackRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String level;
}
