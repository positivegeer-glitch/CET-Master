package com.cet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.entity.UserNote;
import com.cet.mapper.UserNoteMapper;
import com.cet.service.NoteService;
import com.cet.util.SecurityUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NoteServiceImpl implements NoteService {

    private final UserNoteMapper noteMapper;

    public NoteServiceImpl(UserNoteMapper noteMapper) {
        this.noteMapper = noteMapper;
    }

    @Override
    public String get(Long questionId) {
        Long uid = SecurityUtil.currentUserId();
        UserNote n = noteMapper.selectOne(new LambdaQueryWrapper<UserNote>()
                .eq(UserNote::getUserId, uid)
                .eq(UserNote::getQuestionId, questionId));
        return n == null ? "" : (n.getContent() == null ? "" : n.getContent());
    }

    @Override
    public void upsert(Long questionId, String content) {
        Long uid = SecurityUtil.currentUserId();
        UserNote n = noteMapper.selectOne(new LambdaQueryWrapper<UserNote>()
                .eq(UserNote::getUserId, uid)
                .eq(UserNote::getQuestionId, questionId));
        if (n == null) {
            n = new UserNote();
            n.setUserId(uid);
            n.setQuestionId(questionId);
            n.setContent(content);
            n.setUpdatedAt(LocalDateTime.now());
            noteMapper.insert(n);
        } else {
            n.setContent(content);
            n.setUpdatedAt(LocalDateTime.now());
            noteMapper.updateById(n);
        }
    }

    @Override
    public void delete(Long questionId) {
        Long uid = SecurityUtil.currentUserId();
        noteMapper.delete(new LambdaQueryWrapper<UserNote>()
                .eq(UserNote::getUserId, uid)
                .eq(UserNote::getQuestionId, questionId));
    }
}
