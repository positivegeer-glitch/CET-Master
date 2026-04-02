package com.cet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.*;
import com.cet.entity.SysUser;
import com.cet.exception.BizException;
import com.cet.mapper.SysUserMapper;
import com.cet.security.JwtUtil;
import com.cet.security.UserPrincipal;
import com.cet.service.AuthService;
import com.cet.util.SecurityUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(SysUserMapper userMapper,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(LoginRequest req) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername()));
        if (user == null) {
            throw BizException.badRequest("学号或密码错误");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw BizException.badRequest("学号或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }

    @Override
    public LoginResponse register(RegisterRequest req) {
        String username = req.getUsername().trim();
        String nickname = req.getNickname().trim();
        if (!StringUtils.hasText(username) || !StringUtils.hasText(nickname) || !StringUtils.hasText(req.getPassword())) {
            throw BizException.badRequest("请填写完整信息");
        }

        SysUser existing = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (existing != null) {
            throw BizException.badRequest("该学号已注册");
        }

        SysUser u = new SysUser();
        u.setUsername(username);
        u.setNickname(nickname);
        u.setRole("STUDENT");
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        userMapper.insert(u);

        String token = jwtUtil.generateToken(u.getId(), u.getUsername(), u.getRole());
        return new LoginResponse(token, u.getId(), u.getUsername(), u.getNickname(), u.getRole());
    }

    @Override
    public MeResponse me() {
        UserPrincipal u = SecurityUtil.currentUser();
        if (u == null) throw BizException.forbidden("未登录");
        SysUser dbUser = userMapper.selectById(u.getId());
        String nickname = dbUser == null ? null : dbUser.getNickname();
        String role = u.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        return new MeResponse(u.getId(), u.getUsername(), nickname, role);
    }
}
