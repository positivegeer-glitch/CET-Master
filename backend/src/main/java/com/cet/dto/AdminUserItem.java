package com.cet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AdminUserItem {
    private Long id;
    private String username;
    private String nickname;
    private String role;
    private LocalDateTime createdAt;
}
