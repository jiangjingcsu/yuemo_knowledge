package com.yuemo.knowledge.service;

import com.yuemo.knowledge.dto.LoginRequest;
import com.yuemo.knowledge.dto.RegisterRequest;
import com.yuemo.knowledge.vo.LoginVO;
import com.yuemo.knowledge.vo.Result;

public interface UserService {

    Result<Void> sendCode(String email);

    Result<Void> register(RegisterRequest request);

    Result<LoginVO> login(LoginRequest request);

    Result<Void> checkUsername(String username);

    Result<Void> checkEmail(String email);

    Result<Void> changePassword(Long userId, String oldPassword, String newPassword, String confirmPassword);

    Result<Void> sendResetCode(String email);

    Result<Void> resetPassword(String email, String code, String newPassword, String confirmPassword);
}
