package com.cet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.BindPaperRequest;
import com.cet.dto.PaperListItem;
import com.cet.entity.Attempt;
import com.cet.entity.AttemptAnswer;
import com.cet.entity.Paper;
import com.cet.entity.PaperQuestion;
import com.cet.entity.Question;
import com.cet.exception.BizException;
import com.cet.mapper.*;
import com.cet.service.PaperService;
import com.cet.util.Const;
import com.cet.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PaperServiceImpl implements PaperService {

    private final PaperMapper paperMapper;
    private final QuestionMapper questionMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final AttemptMapper attemptMapper;
    private final AttemptAnswerMapper attemptAnswerMapper;

    public PaperServiceImpl(PaperMapper paperMapper,
                            QuestionMapper questionMapper,
                            PaperQuestionMapper paperQuestionMapper,
                            AttemptMapper attemptMapper,
                            AttemptAnswerMapper attemptAnswerMapper) {
        this.paperMapper = paperMapper;
        this.questionMapper = questionMapper;
        this.paperQuestionMapper = paperQuestionMapper;
        this.attemptMapper = attemptMapper;
        this.attemptAnswerMapper = attemptAnswerMapper;
    }

    @Override
    @Transactional
    public Paper bindAndCreate(BindPaperRequest req) {
        List<Question> questions = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .eq(Question::getBankId, req.getBankId())
                .orderByAsc(Question::getSortNo)
                .orderByAsc(Question::getId));
        if (questions.isEmpty()) throw BizException.badRequest("题库中没有题目，无法组卷");

        Paper paper = new Paper();
        paper.setName(req.getName());
        paper.setLevel(req.getLevel());
        paper.setPaperType(Const.PAPER_FIXED);
        paper.setBankId(req.getBankId());
        paper.setAudioPackId(req.getAudioPackId());
        paper.setDurationSec(req.getDurationSec());
        paper.setCreatedBy(SecurityUtil.currentUserId());
        paperMapper.insert(paper);

        List<Question> writing = new ArrayList<>();
        List<Question> listening = new ArrayList<>();
        List<Question> reading = new ArrayList<>();
        List<Question> translation = new ArrayList<>();
        List<Question> other = new ArrayList<>();

        for (Question q : questions) {
            String section = resolveSection(q);
            switch (section) {
                case Const.SECTION_WRITING -> writing.add(q);
                case Const.SECTION_LISTENING -> listening.add(q);
                case Const.SECTION_READING -> reading.add(q);
                case Const.SECTION_TRANSLATION -> translation.add(q);
                default -> other.add(q);
            }
        }

        int seqW = 1, seqL = 1, seqR = 1, seqT = 1, seqO = 1;
        for (Question q : writing) insertPQ(paper.getId(), q.getId(), Const.SECTION_WRITING, seqW++);
        for (Question q : listening) insertPQ(paper.getId(), q.getId(), Const.SECTION_LISTENING, seqL++);
        for (Question q : reading) insertPQ(paper.getId(), q.getId(), Const.SECTION_READING, seqR++);
        for (Question q : translation) insertPQ(paper.getId(), q.getId(), Const.SECTION_TRANSLATION, seqT++);
        for (Question q : other) insertPQ(paper.getId(), q.getId(), "OTHER", seqO++);

        return paper;
    }

    private void insertPQ(Long paperId, Long questionId, String section, int seq) {
        PaperQuestion pq = new PaperQuestion();
        pq.setPaperId(paperId);
        pq.setQuestionId(questionId);
        pq.setSection(section);
        pq.setSeq(seq);
        paperQuestionMapper.insert(pq);
    }

    @Override
//    public List<PaperListItem> listAll() {
//        List<Paper> papers = paperMapper.selectList(new LambdaQueryWrapper<Paper>()
//                .orderByDesc(Paper::getId));
//        return papers.stream().map(this::toListItem).toList();
//    }
    public List<PaperListItem> listAll() {
        List<Paper> papers = paperMapper.selectList(new LambdaQueryWrapper<Paper>()
                // 👇 新增这一行：排除掉学生生成的错题卷（只查普通试卷）
                .ne(Paper::getPaperType, Const.PAPER_GENERATED_WRONG)
                .orderByDesc(Paper::getId));
        return papers.stream().map(this::toListItem).toList();
    }

    @Override
    public List<PaperListItem> listForStudent(String paperType) {
        Long uid = SecurityUtil.currentUserId();
        LambdaQueryWrapper<Paper> wrapper = new LambdaQueryWrapper<Paper>().orderByDesc(Paper::getId);
        if (StringUtils.hasText(paperType)) {
            String normalized = paperType.toUpperCase(Locale.ROOT);
            wrapper.eq(Paper::getPaperType, normalized);
            if (Const.PAPER_GENERATED_WRONG.equals(normalized)) {
                wrapper.eq(Paper::getCreatedBy, uid);
            }
        } else {
            wrapper.and(w -> w.eq(Paper::getPaperType, Const.PAPER_FIXED)
                    .or(q -> q.eq(Paper::getPaperType, Const.PAPER_GENERATED_WRONG).eq(Paper::getCreatedBy, uid)));
        }
        return paperMapper.selectList(wrapper).stream().map(this::toListItem).toList();
    }

    @Override
    @Transactional
    public void deleteWrongPaperForCurrentUser(Long paperId) {
        Long uid = SecurityUtil.currentUserId();
        Paper paper = paperMapper.selectById(paperId);
        if (paper == null) throw BizException.notFound("错题卷不存在");
        if (!Const.PAPER_GENERATED_WRONG.equalsIgnoreCase(paper.getPaperType())) {
            throw BizException.badRequest("只能删除错题模拟卷");
        }
        if (!uid.equals(paper.getCreatedBy())) {
            throw BizException.forbidden("只能删除自己生成的错题模拟卷");
        }

        List<Attempt> attempts = attemptMapper.selectList(new LambdaQueryWrapper<Attempt>()
                .eq(Attempt::getUserId, uid)
                .eq(Attempt::getPaperId, paperId));
        if (!attempts.isEmpty()) {
            Set<Long> attemptIds = attempts.stream().map(Attempt::getId).collect(Collectors.toSet());
            attemptAnswerMapper.delete(new LambdaQueryWrapper<AttemptAnswer>().in(AttemptAnswer::getAttemptId, attemptIds));
            attemptMapper.delete(new LambdaQueryWrapper<Attempt>().in(Attempt::getId, attemptIds));
        }
        paperQuestionMapper.delete(new LambdaQueryWrapper<PaperQuestion>().eq(PaperQuestion::getPaperId, paperId));
        paperMapper.deleteById(paperId);
    }

    private PaperListItem toListItem(Paper p) {
        PaperListItem i = new PaperListItem();
        i.setId(p.getId());
        i.setName(p.getName());
        i.setLevel(p.getLevel());
        i.setPaperType(p.getPaperType());
        i.setBankId(p.getBankId());
        i.setDurationSec(p.getDurationSec());
        i.setSections(new String[]{Const.SECTION_WRITING, Const.SECTION_LISTENING, Const.SECTION_READING, Const.SECTION_TRANSLATION});
        return i;
    }

    private String resolveSection(Question q) {
        Integer sortNo = q.getSortNo();
        if (sortNo != null && sortNo > 0) {
            if (sortNo == 1) return Const.SECTION_WRITING;
            if (sortNo >= 2 && sortNo <= 26) return Const.SECTION_LISTENING;
            if (sortNo >= 27 && sortNo <= 56) return Const.SECTION_READING;
            if (sortNo == 57) return Const.SECTION_TRANSLATION;
        }
        return Const.sectionOf(q.getQType());
    }

    @Override
    public Paper getById(Long paperId) {
        Paper p = paperMapper.selectById(paperId);
        if (p == null) throw BizException.notFound("试卷不存在: " + paperId);
        return p;
    }
}
