package com.cet.dto;

import lombok.Data;

@Data
public class PaperListItem {
    private Long id;
    private String name;
    private String level;
    private String paperType;
    private Long bankId;
    private Integer durationSec;
    private String[] sections;
}
