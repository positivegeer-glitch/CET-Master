package com.cet.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class AttemptDetailResponse {

    private AttemptInfo attempt;
    private PaperInfo paper;
    private List<QuestionView> questions;
    private Map<Long, String> answers;

    // 🌟 这里只写一行就行了，@Data 会自动生成 get 和 set 方法
    private Map<Long, Boolean> correctResults;

    @Data
    public static class AttemptInfo {
        private Long id;
        private String mode;
        private String status;
        private String section;
        private String startedAt;
        private String deadlineAt;
        private String submittedAt;
        private String objectiveScore;
        private String subjectiveScore;
        private String totalScore;
    }

    @Data
    public static class PaperInfo {
        private Long id;
        private String name;
        private String level;
        private Integer durationSec;
    }

    @Data
    public static class QuestionView {
        private Long id;
        private String qType;
        private String stem;
        private String optionsJson;
        private String score;
        private Integer sortNo;
        private String analysis;
        private String sampleAnswer;
        private String answerJson;
        private GroupView group;
        // 🌟 核心修改：增加子题目列表
        private List<QuestionView> children;
    }

    @Data
    public static class GroupView {
        private Long id;
        private String groupType;
        private String groupCode;
        private String materialText;
        private String materialTranslation;
        private String audioCode;
        private String audioUrl;
    }
}
