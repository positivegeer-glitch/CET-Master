package com.cet.dto;

import lombok.Data;

@Data
public class WrongItem {
    private Long id;
    private Long bankId;
    private String bankName;
    private String wrongType;
    private String wrongTypeLabel;
    private Integer questionCount;
    private Integer wrongCount;
    private String lastWrongAt;
}
