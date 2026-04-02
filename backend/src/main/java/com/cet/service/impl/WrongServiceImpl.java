package com.cet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.WrongItem;
import com.cet.entity.QuestionBank;
import com.cet.entity.WrongSection;
import com.cet.mapper.QuestionBankMapper;
import com.cet.mapper.WrongSectionMapper;
import com.cet.service.WrongService;
import com.cet.util.Const;
import com.cet.util.SecurityUtil;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WrongServiceImpl implements WrongService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final WrongSectionMapper wrongSectionMapper;
    private final QuestionBankMapper questionBankMapper;

    public WrongServiceImpl(WrongSectionMapper wrongSectionMapper, QuestionBankMapper questionBankMapper) {
        this.wrongSectionMapper = wrongSectionMapper;
        this.questionBankMapper = questionBankMapper;
    }

    @Override
    public List<WrongItem> listForCurrentUser() {
        Long uid = SecurityUtil.currentUserId();
        List<WrongSection> wrongs = wrongSectionMapper.selectList(new LambdaQueryWrapper<WrongSection>()
                .eq(WrongSection::getUserId, uid)
                .orderByDesc(WrongSection::getLastWrongAt)
                .orderByAsc(WrongSection::getBankId));

        List<Long> bankIds = wrongs.stream().map(WrongSection::getBankId).distinct().toList();
        Map<Long, QuestionBank> bankMap = bankIds.isEmpty() ? Map.of() :
                questionBankMapper.selectBatchIds(bankIds).stream()
                        .collect(Collectors.toMap(QuestionBank::getId, Function.identity()));

        List<WrongItem> items = new ArrayList<>();
        for (WrongSection w : wrongs) {
            WrongItem item = new WrongItem();
            item.setId(w.getId());
            item.setBankId(w.getBankId());
            QuestionBank bank = bankMap.get(w.getBankId());
            item.setBankName(bank == null ? null : bank.getName());
            item.setWrongType(w.getWrongType());
            item.setWrongTypeLabel(Const.wrongTypeLabel(w.getWrongType()));
            item.setQuestionCount(questionCountOf(w.getWrongType()));
            item.setWrongCount(w.getWrongCount());
            item.setLastWrongAt(w.getLastWrongAt() == null ? null : w.getLastWrongAt().format(DT));
            items.add(item);
        }
        return items;
    }

    @Override
    public void deleteForCurrentUser(List<Long> wrongIds) {
        Long uid = SecurityUtil.currentUserId();
        if (wrongIds == null || wrongIds.isEmpty()) return;
        wrongSectionMapper.delete(new LambdaQueryWrapper<WrongSection>()
                .eq(WrongSection::getUserId, uid)
                .in(WrongSection::getId, wrongIds));
    }

    private int questionCountOf(String wrongType) {
        return switch (wrongType) {
            case Const.WRONG_TYPE_PART1, Const.WRONG_TYPE_PART4 -> 1;
            case Const.WRONG_TYPE_SECTION_A, Const.WRONG_TYPE_SECTION_B -> 10;
            case Const.WRONG_TYPE_SECTION_C -> 10;
            default -> 0;
        };
    }
}
