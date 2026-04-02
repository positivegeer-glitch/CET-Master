package com.cet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.entity.Paper;
import com.cet.entity.PaperQuestion;
import com.cet.entity.Question;
import com.cet.entity.WrongSection;
import com.cet.exception.BizException;
import com.cet.mapper.PaperMapper;
import com.cet.mapper.PaperQuestionMapper;
import com.cet.mapper.QuestionMapper;
import com.cet.mapper.WrongSectionMapper;
import com.cet.service.WrongPaperService;
import com.cet.util.Const;
import com.cet.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WrongPaperServiceImpl implements WrongPaperService {

    private final PaperMapper paperMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final QuestionMapper questionMapper;
    private final WrongSectionMapper wrongSectionMapper;

    public WrongPaperServiceImpl(PaperMapper paperMapper,
                                 PaperQuestionMapper paperQuestionMapper,
                                 QuestionMapper questionMapper,
                                 WrongSectionMapper wrongSectionMapper) {
        this.paperMapper = paperMapper;
        this.paperQuestionMapper = paperQuestionMapper;
        this.questionMapper = questionMapper;
        this.wrongSectionMapper = wrongSectionMapper;
    }

    @Override
    @Transactional
    public Long generateForCurrentUser(Long basePaperId, String name, List<String> selectedTypes) {
        Long uid = SecurityUtil.currentUserId();
        Paper base = paperMapper.selectById(basePaperId);
        if (base == null) throw BizException.notFound("基准试卷不存在");
        if (base.getBankId() == null) throw BizException.badRequest("基准试卷缺少 bank_id");

        Set<String> requested = normalizeSelectedTypes(selectedTypes);
        if (requested.isEmpty()) {
            throw BizException.badRequest("请至少选择一个错题题型");
        }

        Set<String> ownedWrongTypes = wrongSectionMapper.selectList(new LambdaQueryWrapper<WrongSection>()
                        .eq(WrongSection::getUserId, uid)
                        .eq(WrongSection::getBankId, base.getBankId()))
                .stream()
                .map(WrongSection::getWrongType)
                .collect(Collectors.toSet());

        Set<String> effectiveWrongTypes = requested.stream()
                .filter(ownedWrongTypes::contains)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        LinkedHashSet<Long> selectedQids = new LinkedHashSet<>();
        for (String wrongType : Const.WRONG_PAPER_ORDER) {
            boolean preferWrong = effectiveWrongTypes.contains(wrongType);
            selectedQids.addAll(pickForType(base.getBankId(), wrongType, preferWrong));
        }

        if (selectedQids.isEmpty()) {
            throw BizException.badRequest("当前题库无法生成错题卷");
        }

        Paper p = new Paper();
        p.setName((name == null || name.isBlank()) ? "结构化错题强化卷" : name);
        p.setLevel(base.getLevel());
        p.setPaperType(Const.PAPER_GENERATED_WRONG);
        p.setBankId(base.getBankId());
        p.setAudioPackId(base.getAudioPackId());
        p.setDurationSec(base.getDurationSec());
        p.setCreatedBy(uid);
        paperMapper.insert(p);

        int seqW = 1, seqR = 1, seqT = 1;
        for (Long qid : selectedQids) {
            Question q = questionMapper.selectById(qid);
            if (q == null) continue;

            String section = Const.sectionOf(q.getQType());
            int seq = switch (section) {
                case Const.SECTION_WRITING -> seqW++;
                case Const.SECTION_READING -> seqR++;
                case Const.SECTION_TRANSLATION -> seqT++;
                default -> 999;
            };

            PaperQuestion pq = new PaperQuestion();
            pq.setPaperId(p.getId());
            pq.setQuestionId(qid);
            pq.setSection(section);
            pq.setSeq(seq);
            paperQuestionMapper.insert(pq);
        }

        return p.getId();
    }

    private Set<String> normalizeSelectedTypes(List<String> selectedTypes) {
        if (selectedTypes == null) return Set.of();
        return selectedTypes.stream()
                .filter(Objects::nonNull)
                .map(s -> s.trim().toUpperCase(Locale.ROOT))
                .filter(Const.WRONG_PAPER_ORDER::contains)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private List<Long> pickForType(Long bankId, String wrongType, boolean preferWrong) {
        List<Question> questions = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .eq(Question::getBankId, bankId)
                .orderByAsc(Question::getSortNo)
                .orderByAsc(Question::getId));

        List<Question> pool = questions.stream()
                .filter(q -> wrongType.equals(Const.wrongTypeOf(q.getSortNo(), q.getQType())))
                .toList();

        if (pool.isEmpty()) {
            return List.of();
        }

        // 无论该题型是否被选中，都保持原题库正序
        return pool.stream()
                .map(Question::getId)
                .toList();
    }
}