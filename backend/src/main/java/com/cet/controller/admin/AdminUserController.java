package com.cet.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.AdminUserItem;
import com.cet.dto.ApiResponse;
import com.cet.entity.*;
import com.cet.exception.BizException;
import com.cet.mapper.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final SysUserMapper userMapper;
    private final AttemptMapper attemptMapper;
    private final AttemptAnswerMapper attemptAnswerMapper;
    private final WrongQuestionMapper wrongQuestionMapper;
    private final WrongSectionMapper wrongSectionMapper;
    private final UserNoteMapper userNoteMapper;
    private final AnnouncementReadMapper announcementReadMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(SysUserMapper userMapper,
                               AttemptMapper attemptMapper,
                               AttemptAnswerMapper attemptAnswerMapper,
                               WrongQuestionMapper wrongQuestionMapper,
                               WrongSectionMapper wrongSectionMapper,
                               UserNoteMapper userNoteMapper,
                               AnnouncementReadMapper announcementReadMapper,
                               PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.attemptMapper = attemptMapper;
        this.attemptAnswerMapper = attemptAnswerMapper;
        this.wrongQuestionMapper = wrongQuestionMapper;
        this.wrongSectionMapper = wrongSectionMapper;
        this.userNoteMapper = userNoteMapper;
        this.announcementReadMapper = announcementReadMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /** 用户列表（默认只看学生） */
    @GetMapping
    public ApiResponse<List<AdminUserItem>> list(@RequestParam(value = "role", required = false, defaultValue = "STUDENT") String role) {
        List<SysUser> users = userMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, role)
                .orderByDesc(SysUser::getId));
        List<AdminUserItem> items = users.stream()
                .map(u -> new AdminUserItem(u.getId(), u.getUsername(), u.getNickname(), u.getRole(), u.getCreatedAt()))
                .toList();
        return ApiResponse.ok(items);
    }

    /** 重置学生密码为 123456 */
    @PostMapping("/{userId}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long userId) {
        SysUser u = userMapper.selectById(userId);
        if (u == null) throw BizException.notFound("用户不存在");
        if (!"STUDENT".equalsIgnoreCase(u.getRole())) {
            throw BizException.badRequest("只能重置学生密码");
        }
        u.setPasswordHash(passwordEncoder.encode("123456"));
        userMapper.updateById(u);
        return ApiResponse.ok();
    }

    /** 删除学生账号（同时清理其作答/错题/笔记/公告已读记录） */
    @DeleteMapping("/{userId}")
    public ApiResponse<Void> delete(@PathVariable Long userId) {
        SysUser u = userMapper.selectById(userId);
        if (u == null) return ApiResponse.ok();
        if (!"STUDENT".equalsIgnoreCase(u.getRole())) {
            throw BizException.badRequest("只能删除学生账号");
        }

        // attempts & answers
        List<Attempt> attempts = attemptMapper.selectList(new LambdaQueryWrapper<Attempt>()
                .eq(Attempt::getUserId, userId));
        if (!attempts.isEmpty()) {
            List<Long> attemptIds = attempts.stream().map(Attempt::getId).toList();
            attemptAnswerMapper.delete(new LambdaQueryWrapper<AttemptAnswer>()
                    .in(AttemptAnswer::getAttemptId, attemptIds));
            attemptMapper.delete(new LambdaQueryWrapper<Attempt>()
                    .in(Attempt::getId, attemptIds));
        }

        wrongQuestionMapper.delete(new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId));
        wrongSectionMapper.delete(new LambdaQueryWrapper<WrongSection>()
                .eq(WrongSection::getUserId, userId));
        userNoteMapper.delete(new LambdaQueryWrapper<UserNote>()
                .eq(UserNote::getUserId, userId));
        announcementReadMapper.delete(new LambdaQueryWrapper<AnnouncementRead>()
                .eq(AnnouncementRead::getUserId, userId));

        userMapper.deleteById(userId);
        return ApiResponse.ok();
    }
}
