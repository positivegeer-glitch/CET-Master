package com.cet.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class QuestionRow {

    @ExcelProperty("group_code")
    private String groupCode;

    @ExcelProperty("group_type")
    private String groupType; // READING/LISTENING/ (can be blank for standalone)

    @ExcelProperty("material_text")
    private String materialText;

    @ExcelProperty("material_translation")
    private String materialTranslation;

    @ExcelProperty("audio_code")
    private String audioCode;

    @ExcelProperty("q_type")
    private String qType;

    @ExcelProperty("stem")
    private String stem;

    @ExcelProperty("option_a")
    private String optionA;
    @ExcelProperty("option_b")
    private String optionB;
    @ExcelProperty("option_c")
    private String optionC;
    @ExcelProperty("option_d")
    private String optionD;

    @ExcelProperty("answer")
    private String answer;

    @ExcelProperty("analysis")
    private String analysis;

    @ExcelProperty("sample_answer")
    private String sampleAnswer;

    @ExcelProperty("score")
    private BigDecimal score;

    @ExcelProperty("sort_no")
    private Integer sortNo;
}
