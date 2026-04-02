package com.cet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.StatsRadar;
import com.cet.dto.StatsTrendPoint;
import com.cet.entity.Attempt;
import com.cet.entity.AttemptAnswer;
import com.cet.entity.Paper;
import com.cet.entity.PaperQuestion;
import com.cet.entity.Question;
import com.cet.mapper.*;
import com.cet.service.StatsService;
import com.cet.util.Const;
import com.cet.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsServiceImpl implements StatsService {

    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final AttemptMapper attemptMapper;
    private final PaperMapper paperMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final QuestionMapper questionMapper;
    private final AttemptAnswerMapper answerMapper;

    public StatsServiceImpl(AttemptMapper attemptMapper,
                            PaperMapper paperMapper,
                            PaperQuestionMapper paperQuestionMapper,
                            QuestionMapper questionMapper,
                            AttemptAnswerMapper answerMapper) {
        this.attemptMapper = attemptMapper;
        this.paperMapper = paperMapper;
        this.paperQuestionMapper = paperQuestionMapper;
        this.questionMapper = questionMapper;
        this.answerMapper = answerMapper;
    }

    @Override
    public List<StatsTrendPoint> scoreTrend(int limit) {
        Long uid = SecurityUtil.currentUserId();
        int lim = Math.max(1, Math.min(limit, 30));
        List<Attempt> attempts = attemptMapper.selectList(new LambdaQueryWrapper<Attempt>()
                .eq(Attempt::getUserId, uid)
                .in(Attempt::getStatus, List.of("SUBMITTED", "EXPIRED"))
                .orderByDesc(Attempt::getSubmittedAt)
                .last("limit " + lim));

        List<StatsTrendPoint> points = new ArrayList<>();
        for (Attempt a : attempts) {
            String date = a.getSubmittedAt() == null ? "" : a.getSubmittedAt().format(D);
            String score = a.getTotalScore() == null ? "0" : a.getTotalScore().toPlainString();
            points.add(new StatsTrendPoint(a.getId(), date, score));
        }
        Collections.reverse(points); // earliest -> latest
        return points;
    }

    @Override
    public StatsRadar radar(int recentAttempts) {
        Long uid = SecurityUtil.currentUserId();
        int n = Math.max(1, Math.min(recentAttempts, 20));

        List<Attempt> attempts = attemptMapper.selectList(new LambdaQueryWrapper<Attempt>()
                .eq(Attempt::getUserId, uid)
                .in(Attempt::getStatus, List.of("SUBMITTED", "EXPIRED"))
                .orderByDesc(Attempt::getSubmittedAt)
                .last("limit " + n));

        if (attempts.isEmpty()) {
            return new StatsRadar(0,0,0,0);
        }

        double listeningScoreSum = 0;
        double readingScoreSum = 0;
        double writingScoreSum = 0;
        double translationScoreSum = 0;
        int count = 0;

        for (Attempt a : attempts) {
            StatsRadar single = computeRadarForAttempt(a);
            if (single == null) continue;
            listeningScoreSum += single.getListening();
            readingScoreSum += single.getReading();
            writingScoreSum += single.getWriting();
            translationScoreSum += single.getTranslation();
            count++;
        }

        if (count == 0) return new StatsRadar(0, 0, 0, 0);

        return new StatsRadar(
                listeningScoreSum / count,
                readingScoreSum / count,
                writingScoreSum / count,
                translationScoreSum / count
        );
    }

    @Override
    public StatsRadar radarByAttempt(Long attemptId) {
        Long uid = SecurityUtil.currentUserId();
        Attempt attempt = attemptMapper.selectOne(new LambdaQueryWrapper<Attempt>()
                .eq(Attempt::getId, attemptId)
                .eq(Attempt::getUserId, uid));
        if (attempt == null) {
            return new StatsRadar(0, 0, 0, 0);
        }
        StatsRadar result = computeRadarForAttempt(attempt);
        return result != null ? result : new StatsRadar(0, 0, 0, 0);
    }

    /**
     * 计算单次考试的四维雷达图数据
     */
    private StatsRadar computeRadarForAttempt(Attempt a) {
        // CET 各部分满分：写作 106.5、听力 248.5、阅读 248.5、翻译 106.5
        double WRITING_MAX = 106.5;
        double LISTENING_MAX = 248.5;
        double READING_MAX = 248.5;

        Paper p = paperMapper.selectById(a.getPaperId());
        if (p == null) return null;

        List<PaperQuestion> pqs = paperQuestionMapper.selectList(new LambdaQueryWrapper<PaperQuestion>()
                .eq(PaperQuestion::getPaperId, p.getId()));

        List<Long> qids = pqs.stream().map(PaperQuestion::getQuestionId).toList();
        if (qids.isEmpty()) return null;

        Map<Long, String> sectionMap = pqs.stream().collect(Collectors.toMap(PaperQuestion::getQuestionId, PaperQuestion::getSection, (x,y)->x));
        List<Question> qs = questionMapper.selectBatchIds(qids);
        Map<Long, Question> qMap = qs.stream().collect(Collectors.toMap(Question::getId, q -> q));

        List<AttemptAnswer> answers = answerMapper.selectList(new LambdaQueryWrapper<AttemptAnswer>()
                .eq(AttemptAnswer::getAttemptId, a.getId()));
        Map<Long, AttemptAnswer> aMap = answers.stream().collect(Collectors.toMap(AttemptAnswer::getQuestionId, x -> x, (x,y)->x));

        BigDecimal listenTotal = BigDecimal.ZERO, listenGot = BigDecimal.ZERO;
        BigDecimal readTotal = BigDecimal.ZERO, readGot = BigDecimal.ZERO;

        for (Long qid : qids) {
            Question q = qMap.get(qid);
            if (q == null) continue;

            String sec = sectionMap.get(qid);
            if (!Const.SECTION_LISTENING.equals(sec) && !Const.SECTION_READING.equals(sec)) continue;

            boolean objective = !Const.SUBJECTIVE_TYPES.contains(q.getQType())
                    && StringUtils.hasText(q.getOptionsJson())
                    && StringUtils.hasText(q.getAnswerJson());

            if (!objective) continue;

            BigDecimal s = q.getScore() == null ? BigDecimal.ZERO : q.getScore();
            AttemptAnswer aa = aMap.get(qid);
            boolean correct = aa != null && Boolean.TRUE.equals(aa.getIsCorrect());

            if (Const.SECTION_LISTENING.equals(sec)) {
                listenTotal = listenTotal.add(s);
                if (correct) listenGot = listenGot.add(s);
            } else if (Const.SECTION_READING.equals(sec)) {
                readTotal = readTotal.add(s);
                if (correct) readGot = readGot.add(s);
            }
        }

        // 听力和阅读：按正确率 × 该部分满分，映射为实际分值
        double listenRatio = listenTotal.doubleValue() <= 0 ? 0 : listenGot.doubleValue() / listenTotal.doubleValue();
        double readRatio = readTotal.doubleValue() <= 0 ? 0 : readGot.doubleValue() / readTotal.doubleValue();
        double listeningScore = listenRatio * LISTENING_MAX;
        double readingScore = readRatio * READING_MAX;

        // 写作和翻译：主观自评总分平分到两个维度，各自上限为 106.5
        double subj = a.getSubjectiveScore() == null ? 0 : a.getSubjectiveScore().doubleValue();
        double halfSubj = Math.max(0, Math.min(subj / 2.0, WRITING_MAX));

        return new StatsRadar(listeningScore, readingScore, halfSubj, halfSubj);
    }
}
