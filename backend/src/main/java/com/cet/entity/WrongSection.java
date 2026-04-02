package com.cet.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wrong_section")
public class WrongSection {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long bankId;
    private String wrongType;
    private Integer wrongCount;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime lastWrongAt;
}
