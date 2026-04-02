package com.cet.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    /** 学号（唯一，对应 sys_user.username） */
    @NotBlank
    private String username;

    /** 昵称 */
    @NotBlank
    private String nickname;

    /** 密码（明文输入，后端会加密保存到 password_hash） */
    @NotBlank
    private String password;
}
