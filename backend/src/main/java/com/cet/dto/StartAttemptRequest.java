package com.cet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StartAttemptRequest {
    @NotNull
    private Long paperId;
    @NotBlank
    private String mode; // PRACTICE/MOCK/WRONG

    private String section; // WRITING/LISTENING/READING/TRANSLATION, 练习分模块时使用
}
