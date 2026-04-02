package com.cet.service;

import com.cet.dto.LoginRequest;
import com.cet.dto.LoginResponse;
import com.cet.dto.MeResponse;
import com.cet.dto.RegisterRequest;

public interface AuthService {
    LoginResponse login(LoginRequest req);

    /** 学生注册 */
    LoginResponse register(RegisterRequest req);

    MeResponse me();
}
