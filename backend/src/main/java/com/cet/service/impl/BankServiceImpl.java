package com.cet.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.CreateBankRequest;
import com.cet.entity.*;
import com.cet.excel.QuestionRow;
import com.cet.exception.BizException;
import com.cet.mapper.*;
import com.cet.service.BankService;
import com.cet.util.JsonUtil;
import com.cet.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BankServiceImpl implements BankService {

    private final QuestionBankMapper bankMapper;
    private final QuestionGroupMapper groupMapper;
    private final QuestionMapper questionMapper;
    private final PaperMapper paperMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final AttemptMapper attemptMapper;
    private final AttemptAnswerMapper attemptAnswerMapper;
    private final WrongQuestionMapper wrongQuestionMapper;
    private final WrongSectionMapper wrongSectionMapper;
    private final UserNoteMapper userNoteMapper;

    public BankServiceImpl(QuestionBankMapper bankMapper,
                           QuestionGroupMapper groupMapper,
                           QuestionMapper questionMapper,
                           PaperMapper paperMapper,
                           PaperQuestionMapper paperQuestionMapper,
                           AttemptMapper attemptMapper,
                           AttemptAnswerMapper attemptAnswerMapper,
                           WrongQuestionMapper wrongQuestionMapper,
                           WrongSectionMapper wrongSectionMapper,
                           UserNoteMapper userNoteMapper) {
        this.bankMapper = bankMapper;
        this.groupMapper = groupMapper;
        this.questionMapper = questionMapper;
        this.paperMapper = paperMapper;
        this.paperQuestionMapper = paperQuestionMapper;
        this.attemptMapper = attemptMapper;
        this.attemptAnswerMapper = attemptAnswerMapper;
        this.wrongQuestionMapper = wrongQuestionMapper;
        this.wrongSectionMapper = wrongSectionMapper;
        this.userNoteMapper = userNoteMapper;
    }

    @Override
    public QuestionBank create(CreateBankRequest req) {
        QuestionBank b = new QuestionBank();
        b.setName(req.getName());
        b.setLevel(req.getLevel());
        b.setSource(req.getSource());
        b.setCreatedBy(SecurityUtil.currentUserId());
        bankMapper.insert(b);
        return b;
    }

    @Override
    public List<QuestionBank> list() {
        return bankMapper.selectList(new LambdaQueryWrapper<QuestionBank>()
                .orderByDesc(QuestionBank::getId));
    }

    @Override
    @Transactional
    public void importExcel(Long bankId, MultipartFile file) {
        QuestionBank bank = bankMapper.selectById(bankId);
        if (bank == null) throw BizException.notFound("题库不存在: " + bankId);

        try (InputStream in = file.getInputStream()) {
            List<QuestionRow> rows = EasyExcel.read(in)
                    .head(QuestionRow.class)
                    .sheet()
                    .doReadSync();

            // cache by group_code
            Map<String, Long> groupCache = new HashMap<>();

            int rowNo = 0;
            for (QuestionRow r : rows) {
                rowNo++;
                String stem = r.getStem();
                if (!StringUtils.hasText(stem)) {
                    continue;
                }

                int sortNo = r.getSortNo() == null || r.getSortNo() <= 0 ? rowNo : r.getSortNo();
                String inferredSection = inferSectionBySortNo(sortNo);
                String qType = StringUtils.hasText(r.getQType()) ? r.getQType().trim() : inferQTypeBySection(inferredSection);

                Long groupId = null;
                String groupCode = StringUtils.hasText(r.getGroupCode()) ? r.getGroupCode().trim() : null;
                String groupType = StringUtils.hasText(r.getGroupType()) ? r.getGroupType().trim() : inferGroupTypeBySection(inferredSection);
                if (StringUtils.hasText(groupCode) && StringUtils.hasText(groupType)) {
                    String key = groupCode;
                    if (!groupCache.containsKey(key)) {
                        QuestionGroup g = groupMapper.selectOne(new LambdaQueryWrapper<QuestionGroup>()
                                .eq(QuestionGroup::getBankId, bankId)
                                .eq(QuestionGroup::getGroupCode, key));
                        if (g == null) {
                            g = new QuestionGroup();
                            g.setBankId(bankId);
                            g.setGroupCode(key);
                            g.setGroupType(groupType);
                            g.setMaterialText(r.getMaterialText());
                            g.setMaterialTranslation(r.getMaterialTranslation());
                            g.setAudioCode(r.getAudioCode());
                            groupMapper.insert(g);
                        } else {
                            // update material if provided
                            boolean needUpdate = false;
                            if (StringUtils.hasText(r.getMaterialText()) && !StringUtils.hasText(g.getMaterialText())) {
                                g.setMaterialText(r.getMaterialText());
                                needUpdate = true;
                            }
                            if (StringUtils.hasText(r.getMaterialTranslation()) && !StringUtils.hasText(g.getMaterialTranslation())) {
                                g.setMaterialTranslation(r.getMaterialTranslation());
                                needUpdate = true;
                            }
                            if (StringUtils.hasText(r.getAudioCode()) && !StringUtils.hasText(g.getAudioCode())) {
                                g.setAudioCode(r.getAudioCode());
                                needUpdate = true;
                            }
                            if (needUpdate) groupMapper.updateById(g);
                        }
                        groupCache.put(key, g.getId());
                    }
                    groupId = groupCache.get(key);
                }

                Question q = new Question();
                q.setBankId(bankId);
                q.setGroupId(groupId);
                q.setQType(qType);
                q.setStem(stem);

                // Build options json if objective
                if (StringUtils.hasText(r.getOptionA()) || StringUtils.hasText(r.getOptionB())
                        || StringUtils.hasText(r.getOptionC()) || StringUtils.hasText(r.getOptionD())) {
                    Map<String, String> options = new HashMap<>();
                    if (StringUtils.hasText(r.getOptionA())) options.put("A", r.getOptionA());
                    if (StringUtils.hasText(r.getOptionB())) options.put("B", r.getOptionB());
                    if (StringUtils.hasText(r.getOptionC())) options.put("C", r.getOptionC());
                    if (StringUtils.hasText(r.getOptionD())) options.put("D", r.getOptionD());
                    q.setOptionsJson(JsonUtil.toJson(options));
                }

                if (StringUtils.hasText(r.getAnswer())) {
                    q.setAnswerJson(JsonUtil.toJson(Map.of("ans", r.getAnswer().trim())));
                }

                q.setAnalysis(r.getAnalysis());
                q.setSampleAnswer(r.getSampleAnswer());

                BigDecimal score = r.getScore();
                q.setScore(score == null ? BigDecimal.ZERO : score);
                q.setSortNo(sortNo);

                questionMapper.insert(q);
            }
        } catch (Exception e) {
            throw BizException.badRequest("Excel 导入失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteBank(Long bankId) {
        QuestionBank bank = bankMapper.selectById(bankId);
        if (bank == null) return;

        // 1) get all questions under bank
        List<Question> questions = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .eq(Question::getBankId, bankId));
        List<Long> qids = questions.stream().map(Question::getId).toList();

        if (!qids.isEmpty()) {
            // delete user notes & wrongs referencing these questions
            userNoteMapper.delete(new LambdaQueryWrapper<UserNote>().in(UserNote::getQuestionId, qids));
            wrongQuestionMapper.delete(new LambdaQueryWrapper<WrongQuestion>().in(WrongQuestion::getQuestionId, qids));

            // delete paper_question rows referencing these questions
            paperQuestionMapper.delete(new LambdaQueryWrapper<PaperQuestion>().in(PaperQuestion::getQuestionId, qids));

            // delete attempt answers referencing these questions (join is hard, use in)
            attemptAnswerMapper.delete(new LambdaQueryWrapper<AttemptAnswer>().in(AttemptAnswer::getQuestionId, qids));

            // delete questions
            questionMapper.delete(new LambdaQueryWrapper<Question>().eq(Question::getBankId, bankId));
        }

        wrongSectionMapper.delete(new LambdaQueryWrapper<WrongSection>().eq(WrongSection::getBankId, bankId));

        // 2) delete groups
        groupMapper.delete(new LambdaQueryWrapper<QuestionGroup>().eq(QuestionGroup::getBankId, bankId));

        // 3) delete papers created from this bank
        List<Paper> papers = paperMapper.selectList(new LambdaQueryWrapper<Paper>().eq(Paper::getBankId, bankId));
        List<Long> pids = papers.stream().map(Paper::getId).toList();
        if (!pids.isEmpty()) {
            paperQuestionMapper.delete(new LambdaQueryWrapper<PaperQuestion>().in(PaperQuestion::getPaperId, pids));
            // delete attempts & attempt answers (answers already removed by questionId cleanup, but keep safe)
            List<Attempt> attempts = attemptMapper.selectList(new LambdaQueryWrapper<Attempt>().in(Attempt::getPaperId, pids));
            List<Long> aids = attempts.stream().map(Attempt::getId).toList();
            if (!aids.isEmpty()) {
                attemptAnswerMapper.delete(new LambdaQueryWrapper<AttemptAnswer>().in(AttemptAnswer::getAttemptId, aids));
                attemptMapper.delete(new LambdaQueryWrapper<Attempt>().in(Attempt::getId, aids));
            }
            paperMapper.delete(new LambdaQueryWrapper<Paper>().in(Paper::getId, pids));
        }

        // 4) delete bank
        bankMapper.deleteById(bankId);
    }


    private String inferSectionBySortNo(int sortNo) {
        if (sortNo == 1) return "WRITING";
        if (sortNo >= 2 && sortNo <= 26) return "LISTENING";
        if (sortNo >= 27 && sortNo <= 56) return "READING";
        if (sortNo == 57) return "TRANSLATION";
        return null;
    }

    private String inferQTypeBySection(String section) {
        if ("WRITING".equals(section)) return "WRITE";
        if ("TRANSLATION".equals(section)) return "TRANSLATE";
        if ("LISTENING".equals(section)) return "LISTEN_AUTO";
        if ("READING".equals(section)) return "READ_AUTO";
        return "UNKNOWN";
    }

    private String inferGroupTypeBySection(String section) {
        if ("LISTENING".equals(section) || "READING".equals(section)) return section;
        return null;
    }

}
