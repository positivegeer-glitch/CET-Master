package com.cet.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.entity.SysUser;
import com.cet.mapper.SysUserMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;

    public UserDetailsServiceImpl(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser u = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (u == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return new UserPrincipal(u.getId(), u.getUsername(), u.getPasswordHash(), u.getRole());
    }

    public UserPrincipal loadById(Long id) {
        SysUser u = sysUserMapper.selectById(id);
        if (u == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return new UserPrincipal(u.getId(), u.getUsername(), u.getPasswordHash(), u.getRole());
    }
}
