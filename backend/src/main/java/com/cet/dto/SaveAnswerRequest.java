package com.cet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SaveAnswerRequest {
    @NotNull
    private Long questionId;
    private String answerText; // "A"/"B"/... or essay text
}
