package com.cet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.AttemptDetailResponse;
import com.cet.dto.SaveAnswerRequest;
import com.cet.dto.StartAttemptRequest;
import com.cet.dto.SubmitResponse;
import com.cet.entity.*;
import com.cet.exception.BizException;
import com.cet.mapper.*;
import com.cet.service.AttemptService;
import com.cet.util.Const;
import com.cet.util.SecurityUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AttemptServiceImpl implements AttemptService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final AttemptMapper attemptMapper;
    private final AttemptAnswerMapper answerMapper;
    private final PaperMapper paperMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final QuestionMapper questionMapper;
    private final QuestionGroupMapper groupMapper;
    private final AudioResourceMapper audioResMapper;
    private final WrongSectionMapper wrongSectionMapper;

    public AttemptServiceImpl(AttemptMapper attemptMapper,
                              AttemptAnswerMapper answerMapper,
                              PaperMapper paperMapper,
                              PaperQuestionMapper paperQuestionMapper,
                              QuestionMapper questionMapper,
                              QuestionGroupMapper groupMapper,
                              AudioResourceMapper audioResMapper,
                              WrongSectionMapper wrongSectionMapper) {
        this.attemptMapper = attemptMapper;
        this.answerMapper = answerMapper;
        this.paperMapper = paperMapper;
        this.paperQuestionMapper = paperQuestionMapper;
        this.questionMapper = questionMapper;
        this.groupMapper = groupMapper;
        this.audioResMapper = audioResMapper;
        this.wrongSectionMapper = wrongSectionMapper;
    }

    @Override
    @Transactional
    public Long start(StartAttemptRequest req) {
        Long uid = SecurityUtil.currentUserId();
        Paper paper = paperMapper.selectById(req.getPaperId());
        if (paper == null) throw BizException.notFound("试卷不存在");

        String mode = req.getMode().toUpperCase(Locale.ROOT);
        if (!List.of(Const.MODE_PRACTICE, Const.MODE_MOCK, Const.MODE_WRONG).contains(mode)) {
            throw BizException.badRequest("mode 必须是 PRACTICE/MOCK/WRONG");
        }

        String section = normalizeSection(req.getSection());
        if (Const.MODE_PRACTICE.equals(mode)) {
            Attempt exist = attemptMapper.selectOne(new LambdaQueryWrapper<Attempt>()
                    .eq(Attempt::getUserId, uid)
                    .eq(Attempt::getPaperId, req.getPaperId())
                    .eq(Attempt::getMode, Const.MODE_PRACTICE)
                    .eq(section != null, Attempt::getSection, section)
                    .isNull(section == null, Attempt::getSection)
                    .eq(Attempt::getStatus, "IN_PROGRESS")
                    .orderByDesc(Attempt::getId)
                    .last("limit 1"));
            if (exist != null) return exist.getId();
        }

        Attempt a = new Attempt();
        a.setUserId(uid);
        a.setPaperId(req.getPaperId());
        a.setMode(mode);
        a.setSection(section);
        a.setStatus("IN_PROGRESS");
        a.setStartedAt(LocalDateTime.now());
        if (Const.MODE_MOCK.equals(mode)) {
            a.setDeadlineAt(a.getStartedAt().plusSeconds(paper.getDurationSec()));
        }
        a.setObjectiveScore(BigDecimal.ZERO);
        a.setSubjectiveScore(BigDecimal.ZERO);
        a.setTotalScore(BigDecimal.ZERO);
        attemptMapper.insert(a);
        return a.getId();
    }

    @Override
    public AttemptDetailResponse detail(Long attemptId) {
        Long uid = SecurityUtil.currentUserId();
        Attempt attempt = attemptMapper.selectById(attemptId);
        if (attempt == null) throw BizException.notFound("作答记录不存在");
        if (!Objects.equals(attempt.getUserId(), uid)) throw BizException.forbidden("无权访问");

        if (Const.MODE_MOCK.equals(attempt.getMode()) && "IN_PROGRESS".equals(attempt.getStatus())
                && attempt.getDeadlineAt() != null && LocalDateTime.now().isAfter(attempt.getDeadlineAt())) {
            submit(attemptId);
            attempt = attemptMapper.selectById(attemptId);
        }

        Paper paper = paperMapper.selectById(attempt.getPaperId());
        if (paper == null) throw BizException.notFound("试卷不存在");

        LambdaQueryWrapper<PaperQuestion> pqWrapper = new LambdaQueryWrapper<PaperQuestion>()
                .eq(PaperQuestion::getPaperId, paper.getId())
                .last("order by field(section,'WRITING','LISTENING','READING','TRANSLATION','OTHER'), seq asc");
        if (StringUtils.hasText(attempt.getSection())) {
            pqWrapper.eq(PaperQuestion::getSection, attempt.getSection());
        }
        List<PaperQuestion> pqs = paperQuestionMapper.selectList(pqWrapper);

        List<Long> qids = pqs.stream().map(PaperQuestion::getQuestionId).toList();
        if (qids.isEmpty()) throw BizException.badRequest("试卷暂无题目");

        List<Question> questions = questionMapper.selectBatchIds(qids);
        Map<Long, Question> qMap = questions.stream().collect(Collectors.toMap(Question::getId, q -> q));

        Set<Long> groupIds = questions.stream().map(Question::getGroupId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, QuestionGroup> gMap = new HashMap<>();
        if (!groupIds.isEmpty()) {
            List<QuestionGroup> groups = groupMapper.selectBatchIds(groupIds);
            for (QuestionGroup g : groups) gMap.put(g.getId(), g);
        }

        Map<String, String> audioCodeToUrl = new HashMap<>();
        if (paper.getAudioPackId() != null) {
            List<AudioResource> ars = audioResMapper.selectList(new LambdaQueryWrapper<AudioResource>()
                    .eq(AudioResource::getPackId, paper.getAudioPackId()));
            for (AudioResource ar : ars) audioCodeToUrl.put(ar.getAudioCode(), ar.getFilePath());
        }

        List<AttemptAnswer> answers = answerMapper.selectList(new LambdaQueryWrapper<AttemptAnswer>()
                .eq(AttemptAnswer::getAttemptId, attemptId));

        // 🌟 修正点：修复 Java 二元运算符错误
        Map<Long, String> ansMap = answers.stream().collect(Collectors.toMap(AttemptAnswer::getQuestionId,
                a -> a.getAnswerText() == null ? "" : a.getAnswerText(),
                (a,b) -> b));

        Map<Long, Boolean> correctMap = answers.stream()
                .filter(a -> a.getIsCorrect() != null)
                .collect(Collectors.toMap(AttemptAnswer::getQuestionId, AttemptAnswer::getIsCorrect, (a, b) -> b));

        boolean isMockDuringExam = Const.MODE_MOCK.equals(attempt.getMode()) && "IN_PROGRESS".equals(attempt.getStatus());
        boolean hideAid = isMockDuringExam;

        AttemptDetailResponse resp = new AttemptDetailResponse();

        AttemptDetailResponse.AttemptInfo ai = new AttemptDetailResponse.AttemptInfo();
        ai.setId(attempt.getId());
        ai.setMode(attempt.getMode());
        ai.setStatus(attempt.getStatus());
        ai.setSection(attempt.getSection());
        ai.setStartedAt(attempt.getStartedAt() == null ? null : attempt.getStartedAt().format(DT));
        ai.setDeadlineAt(attempt.getDeadlineAt() == null ? null : attempt.getDeadlineAt().format(DT));
        ai.setSubmittedAt(attempt.getSubmittedAt() == null ? null : attempt.getSubmittedAt().format(DT));
        ai.setObjectiveScore(attempt.getObjectiveScore() == null ? "0" : attempt.getObjectiveScore().toPlainString());
        ai.setSubjectiveScore(attempt.getSubjectiveScore() == null ? "0" : attempt.getSubjectiveScore().toPlainString());
        ai.setTotalScore(attempt.getTotalScore() == null ? "0" : attempt.getTotalScore().toPlainString());
        resp.setAttempt(ai);

        AttemptDetailResponse.PaperInfo pi = new AttemptDetailResponse.PaperInfo();
        pi.setId(paper.getId());
        pi.setName(paper.getName());
        pi.setLevel(paper.getLevel());
        pi.setDurationSec(paper.getDurationSec());
        resp.setPaper(pi);

        List<AttemptDetailResponse.QuestionView> qViews = new ArrayList<>();
        for (PaperQuestion pq : pqs) {
            Question q = qMap.get(pq.getQuestionId());
            if (q == null) continue;

            AttemptDetailResponse.QuestionView qv = new AttemptDetailResponse.QuestionView();
            qv.setId(q.getId());
            qv.setQType(q.getQType());
            qv.setStem(q.getStem());
            qv.setOptionsJson(q.getOptionsJson());
            qv.setScore(q.getScore() == null ? "0" : q.getScore().toPlainString());
            qv.setSortNo(q.getSortNo());
            if (!hideAid) {
                qv.setAnalysis(q.getAnalysis());
                qv.setSampleAnswer(q.getSampleAnswer());
                qv.setAnswerJson(q.getAnswerJson());
            }

            if (q.getGroupId() != null && gMap.containsKey(q.getGroupId())) {
                QuestionGroup g = gMap.get(q.getGroupId());
                AttemptDetailResponse.GroupView gv = new AttemptDetailResponse.GroupView();
                gv.setId(g.getId());
                gv.setGroupType(g.getGroupType());
                gv.setGroupCode(g.getGroupCode());
                gv.setMaterialText(g.getMaterialText());
                gv.setMaterialTranslation(hideAid ? null : g.getMaterialTranslation());
                gv.setAudioCode(g.getAudioCode());
                if (StringUtils.hasText(g.getAudioCode())) {
                    gv.setAudioUrl(audioCodeToUrl.get(g.getAudioCode()));
                }
                qv.setGroup(gv);
            }
            qViews.add(qv);
        }

        resp.setQuestions(qViews);
        resp.setAnswers(ansMap);
        resp.setCorrectResults(correctMap);
        return resp;
    }

    @Override
    @Transactional
    public void saveAnswer(Long attemptId, SaveAnswerRequest req) {
        Long uid = SecurityUtil.currentUserId();
        Attempt attempt = attemptMapper.selectById(attemptId);
        if (attempt == null) throw BizException.notFound("作答记录不存在");
        if (!"IN_PROGRESS".equals(attempt.getStatus())) throw BizException.badRequest("无法修改已提交作答");

        AttemptAnswer exist = answerMapper.selectOne(new LambdaQueryWrapper<AttemptAnswer>()
                .eq(AttemptAnswer::getAttemptId, attemptId)
                .eq(AttemptAnswer::getQuestionId, req.getQuestionId()));
        if (exist == null) {
            AttemptAnswer a = new AttemptAnswer();
            a.setAttemptId(attemptId);
            a.setQuestionId(req.getQuestionId());
            a.setAnswerText(req.getAnswerText());
            a.setIsCorrect(null);
            a.setSavedAt(LocalDateTime.now());
            answerMapper.insert(a);
        } else {
            exist.setAnswerText(req.getAnswerText());
            exist.setSavedAt(LocalDateTime.now());
            answerMapper.updateById(exist);
        }
    }

    @Override
    @Transactional
    public SubmitResponse submit(Long attemptId) {
        Long uid = SecurityUtil.currentUserId();
        Attempt attempt = attemptMapper.selectById(attemptId);
        if (attempt == null) throw BizException.notFound("作答记录不存在");
        if ("SUBMITTED".equals(attempt.getStatus()) || "EXPIRED".equals(attempt.getStatus())) {
            return new SubmitResponse(attempt.getId(), attempt.getObjectiveScore(), attempt.getSubjectiveScore(), attempt.getTotalScore(), attempt.getStatus());
        }

        Paper paper = paperMapper.selectById(attempt.getPaperId());
        String status = "SUBMITTED";
        if (Const.MODE_MOCK.equals(attempt.getMode()) && attempt.getDeadlineAt() != null && LocalDateTime.now().isAfter(attempt.getDeadlineAt())) {
            status = "EXPIRED";
        }

        List<PaperQuestion> pqs = paperQuestionMapper.selectList(new LambdaQueryWrapper<PaperQuestion>().eq(PaperQuestion::getPaperId, paper.getId()));
        List<Long> qids = pqs.stream().map(PaperQuestion::getQuestionId).toList();
        List<Question> questions = questionMapper.selectBatchIds(qids);
        Map<Long, Question> qMap = questions.stream().collect(Collectors.toMap(Question::getId, q -> q));

        List<AttemptAnswer> answers = answerMapper.selectList(new LambdaQueryWrapper<AttemptAnswer>().eq(AttemptAnswer::getAttemptId, attemptId));
        Map<Long, AttemptAnswer> aMap = answers.stream().collect(Collectors.toMap(AttemptAnswer::getQuestionId, a -> a, (a,b) -> b));

        BigDecimal objective = BigDecimal.ZERO;

        for (Long qid : qids) {
            Question q = qMap.get(qid);
            if (q == null) continue;
            boolean subjective = Const.SUBJECTIVE_TYPES.contains(q.getQType());
            boolean hasStd = StringUtils.hasText(q.getAnswerJson());
            boolean objectiveType = !subjective && hasStd;
            if (!objectiveType) continue;

            String correctAns = parseStdAns(q.getAnswerJson());
            AttemptAnswer aa = aMap.get(qid);
            String userAns = aa == null ? "" : (aa.getAnswerText() == null ? "" : aa.getAnswerText().trim());
            String cleanStd = correctAns.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
            String cleanUser = userAns.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
            boolean isCorrect = StringUtils.hasText(cleanUser) && cleanUser.equals(cleanStd);

            if (aa != null) {
                aa.setIsCorrect(isCorrect);
                aa.setSavedAt(LocalDateTime.now());
                answerMapper.updateById(aa);
            } else {
                AttemptAnswer newA = new AttemptAnswer();
                newA.setAttemptId(attemptId);
                newA.setQuestionId(qid);
                newA.setAnswerText("");
                newA.setIsCorrect(false);
                newA.setSavedAt(LocalDateTime.now());
                answerMapper.insert(newA);
            }
            if (isCorrect) {
                objective = objective.add(q.getScore() == null ? BigDecimal.ZERO : q.getScore());
            }
        }

        attempt.setObjectiveScore(objective);
        attempt.setSubjectiveScore(BigDecimal.ZERO);
        attempt.setTotalScore(objective);
        attempt.setStatus(status);
        attempt.setSubmittedAt(LocalDateTime.now());
        attemptMapper.updateById(attempt);

        if (Const.MODE_MOCK.equals(attempt.getMode())) {
            collectWrongSections(uid, paper.getBankId(), qids, qMap, aMap);
        }
        return new SubmitResponse(attempt.getId(), objective, BigDecimal.ZERO, objective, status);
    }

    private void collectWrongSections(Long userId, Long bankId, List<Long> qids, Map<Long, Question> qMap, Map<Long, AttemptAnswer> aMap) {
        Map<String, BigDecimal> possible = new HashMap<>();
        Map<String, BigDecimal> earned = new HashMap<>();
        for (Long qid : qids) {
            Question q = qMap.get(qid);
            if (q == null) continue;
            String wrongType = Const.wrongTypeOf(q.getSortNo(), q.getQType());
            if (!StringUtils.hasText(wrongType)) continue;
            BigDecimal score = q.getScore() == null ? BigDecimal.ZERO : q.getScore();
            possible.merge(wrongType, score, BigDecimal::add);
            AttemptAnswer aa = aMap.get(qid);
            if (aa != null && Boolean.TRUE.equals(aa.getIsCorrect())) {
                earned.merge(wrongType, score, BigDecimal::add);
            }
        }
        for (Map.Entry<String, BigDecimal> e : possible.entrySet()) {
            if (e.getValue().compareTo(BigDecimal.ZERO) <= 0) continue;
            BigDecimal got = earned.getOrDefault(e.getKey(), BigDecimal.ZERO);
            if (got.divide(e.getValue(), 4, java.math.RoundingMode.HALF_UP).compareTo(new BigDecimal("0.7")) < 0) {
                upsertWrongSection(userId, bankId, e.getKey());
            }
        }
    }

    private void upsertWrongSection(Long userId, Long bankId, String wrongType) {
        WrongSection w = wrongSectionMapper.selectOne(new LambdaQueryWrapper<WrongSection>().eq(WrongSection::getUserId, userId).eq(WrongSection::getBankId, bankId).eq(WrongSection::getWrongType, wrongType));
        if (w == null) {
            w = new WrongSection(); w.setUserId(userId); w.setBankId(bankId); w.setWrongType(wrongType); w.setWrongCount(1); w.setLastWrongAt(LocalDateTime.now());
            wrongSectionMapper.insert(w);
        } else {
            w.setWrongCount(w.getWrongCount() == null ? 1 : w.getWrongCount() + 1);
            w.setLastWrongAt(LocalDateTime.now());
            wrongSectionMapper.updateById(w);
        }
    }

    private String parseStdAns(String answerJson) {
        if (!StringUtils.hasText(answerJson)) return "";
        try {
            String trimmed = answerJson.trim();
            if (trimmed.startsWith("{")) {
                JsonNode node = MAPPER.readTree(trimmed);
                JsonNode ans = node.get("ans");
                return ans == null ? "" : ans.asText("").trim();
            }
            return trimmed.replaceAll("[\"\\[\\]]", "").trim();
        } catch (Exception e) { return ""; }
    }

    @Override
    @Transactional
    public void setSelfScore(Long attemptId, int subjectiveScore) {
        Attempt attempt = attemptMapper.selectById(attemptId);
        if (attempt == null) throw BizException.notFound("作答记录不存在");

        // 🌟 核心逻辑：设置主观分并累加客观分，重新计算总分入库
        BigDecimal sub = new BigDecimal(subjectiveScore);
        BigDecimal obj = attempt.getObjectiveScore() == null ? BigDecimal.ZERO : attempt.getObjectiveScore();

        attempt.setSubjectiveScore(sub);
        attempt.setTotalScore(obj.add(sub));

        attemptMapper.updateById(attempt);
    }

    @Override
    @Transactional
    public void resetPracticeAttempt(Long attemptId) {
        Attempt attempt = attemptMapper.selectById(attemptId);
        if (attempt == null) throw BizException.notFound("作答记录不存在");
        answerMapper.delete(new LambdaQueryWrapper<AttemptAnswer>().eq(AttemptAnswer::getAttemptId, attemptId));
        attempt.setStatus("IN_PROGRESS");
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setObjectiveScore(BigDecimal.ZERO);
        attempt.setSubjectiveScore(BigDecimal.ZERO);
        attempt.setTotalScore(BigDecimal.ZERO);
        attemptMapper.updateById(attempt);
    }

    private String normalizeSection(String section) {
        if (!StringUtils.hasText(section)) return null;
        String value = section.trim().toUpperCase(Locale.ROOT);
        if (!Set.of(Const.SECTION_WRITING, Const.SECTION_LISTENING, Const.SECTION_READING, Const.SECTION_TRANSLATION).contains(value)) {
            throw BizException.badRequest("section 必须是 WRITING/LISTENING/READING/TRANSLATION");
        }
        return value;
    }
}
