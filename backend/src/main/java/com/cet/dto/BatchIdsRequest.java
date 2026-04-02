package com.cet.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BatchIdsRequest {
    @NotEmpty
    private List<Long> ids;
}
