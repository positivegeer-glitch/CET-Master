package com.cet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bankId;
    private Long groupId;

    private String qType;
    private String stem;

    private String optionsJson;
    private String answerJson;

    private String analysis;
    private String sampleAnswer;

    private BigDecimal score;
    private Integer sortNo;
}
