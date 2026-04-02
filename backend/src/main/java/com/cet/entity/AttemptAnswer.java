package com.cet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("attempt_answer")
public class AttemptAnswer {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long attemptId;
    private Long questionId;

    private String answerText;
    private Boolean isCorrect;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime savedAt;
}
