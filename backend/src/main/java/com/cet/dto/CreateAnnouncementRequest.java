package com.cet.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateAnnouncementRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String contentHtml;
    private String status = "PUBLISHED"; // DRAFT/PUBLISHED
}
