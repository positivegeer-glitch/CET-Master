package com.cet.controller.student;

import com.cet.dto.*;
import com.cet.entity.SysUser;
import com.cet.exception.BizException;
import com.cet.mapper.SysUserMapper;
import com.cet.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/profile")
public class StudentProfileController {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public StudentProfileController(SysUserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ApiResponse<MeResponse> me() {
        Long uid = SecurityUtil.currentUserId();
        SysUser u = userMapper.selectById(uid);
        if (u == null) throw BizException.forbidden("未登录");
        return ApiResponse.ok(new MeResponse(u.getId(), u.getUsername(), u.getNickname(), u.getRole()));
    }

    @PutMapping("/nickname")
    public ApiResponse<Void> updateNickname(@Valid @RequestBody UpdateNicknameRequest req) {
        Long uid = SecurityUtil.currentUserId();
        SysUser u = userMapper.selectById(uid);
        if (u == null) throw BizException.forbidden("未登录");
        u.setNickname(req.getNickname().trim());
        userMapper.updateById(u);
        return ApiResponse.ok();
    }

    @PutMapping("/password")
    public ApiResponse<Void> updatePassword(@Valid @RequestBody UpdatePasswordRequest req) {
        Long uid = SecurityUtil.currentUserId();
        SysUser u = userMapper.selectById(uid);
        if (u == null) throw BizException.forbidden("未登录");
        if (!passwordEncoder.matches(req.getOldPassword(), u.getPasswordHash())) {
            throw BizException.badRequest("原密码不正确");
        }
        u.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        userMapper.updateById(u);
        return ApiResponse.ok();
    }
}
