package com.cet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("question_group")
public class QuestionGroup {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bankId;
    private String groupCode;
    private String groupType; // READING/LISTENING
    private String materialText;
    private String materialTranslation;
    private String audioCode;
}
