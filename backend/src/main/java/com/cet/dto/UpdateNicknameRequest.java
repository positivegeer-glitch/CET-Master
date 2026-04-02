package com.cet.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateNicknameRequest {
    @NotBlank
    private String nickname;
}
