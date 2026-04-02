package com.cet.util;

import java.util.List;
import java.util.Set;

public class Const {
    private Const() {}

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STUDENT = "STUDENT";

    public static final String MODE_PRACTICE = "PRACTICE";
    public static final String MODE_MOCK = "MOCK";
    public static final String MODE_WRONG = "WRONG";

    public static final String PAPER_FIXED = "FIXED";
    public static final String PAPER_GENERATED_WRONG = "GENERATED_WRONG";

    public static final String SECTION_WRITING = "WRITING";
    public static final String SECTION_LISTENING = "LISTENING";
    public static final String SECTION_READING = "READING";
    public static final String SECTION_TRANSLATION = "TRANSLATION";

    public static final String Q_WRITE = "WRITE";
    public static final String Q_TRANSLATE = "TRANSLATE";

    public static final Set<String> SUBJECTIVE_TYPES = Set.of(Q_WRITE, Q_TRANSLATE);

    public static final String WRONG_TYPE_PART1 = "PART1_WRITING";
    public static final String WRONG_TYPE_SECTION_A = "SECTION_A";
    public static final String WRONG_TYPE_SECTION_B = "SECTION_B";
    public static final String WRONG_TYPE_SECTION_C = "SECTION_C";
    public static final String WRONG_TYPE_PART4 = "PART4_TRANSLATION";

    public static final List<String> WRONG_PAPER_ORDER = List.of(
            WRONG_TYPE_PART1,
            WRONG_TYPE_SECTION_A,
            WRONG_TYPE_SECTION_B,
            WRONG_TYPE_SECTION_C,
            WRONG_TYPE_PART4
    );

    public static boolean isListening(String qType) {
        return qType != null && qType.startsWith("LISTEN");
    }
    public static boolean isReading(String qType) {
        return qType != null && qType.startsWith("READ");
    }

    public static String sectionOf(String qType) {
        if (qType == null) return "UNKNOWN";
        if (Q_WRITE.equals(qType)) return SECTION_WRITING;
        if (Q_TRANSLATE.equals(qType)) return SECTION_TRANSLATION;
        if (isListening(qType)) return SECTION_LISTENING;
        if (isReading(qType)) return SECTION_READING;
        return "OTHER";
    }

    public static String wrongTypeOf(Integer sortNo, String qType) {
        if (sortNo != null) {
            if (sortNo == 1) return WRONG_TYPE_PART1;
            if (sortNo >= 2 && sortNo <= 26) return null;
            if (sortNo >= 27 && sortNo <= 36) return WRONG_TYPE_SECTION_A;
            if (sortNo >= 37 && sortNo <= 46) return WRONG_TYPE_SECTION_B;
            if (sortNo >= 47 && sortNo <= 56) return WRONG_TYPE_SECTION_C;
            if (sortNo == 57) return WRONG_TYPE_PART4;
        }
        if (Q_WRITE.equals(qType)) return WRONG_TYPE_PART1;
        if (Q_TRANSLATE.equals(qType)) return WRONG_TYPE_PART4;
        if ("READ_BANK".equals(qType)) return WRONG_TYPE_SECTION_A;
        if ("READ_MATCH".equals(qType)) return WRONG_TYPE_SECTION_B;
        if ("READ_CAREFUL".equals(qType)) return WRONG_TYPE_SECTION_C;
        return null;
    }

    public static String wrongTypeLabel(String wrongType) {
        if (wrongType == null) return "";
        return switch (wrongType) {
            case WRONG_TYPE_PART1 -> "Part I 写作";
            case WRONG_TYPE_SECTION_A -> "Section A 选词填空";
            case WRONG_TYPE_SECTION_B -> "Section B 段落匹配";
            case WRONG_TYPE_SECTION_C -> "Section C 仔细阅读";
            case WRONG_TYPE_PART4 -> "Part IV 翻译";
            default -> wrongType;
        };
    }
}
