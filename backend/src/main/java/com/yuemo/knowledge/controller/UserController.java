package com.yuemo.knowledge.controller;

import com.yuemo.knowledge.constant.ApiConstants;
import com.yuemo.knowledge.dto.LoginRequest;
import com.yuemo.knowledge.dto.RegisterRequest;
import com.yuemo.knowledge.service.UserService;
import com.yuemo.knowledge.util.UserContext;
import com.yuemo.knowledge.vo.LoginVO;
import com.yuemo.knowledge.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户接口")
@RestController
@RequestMapping(ApiConstants.USER)
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    @Operation(summary = "发送验证码")
    @PostMapping(ApiConstants.USER_SEND_CODE)
    public Result<Void> sendCode(@RequestParam @NotBlank @Email String email) {
        return userService.sendCode(email);
    }

    @Operation(summary = "检查用户名")
    @GetMapping(ApiConstants.USER_CHECK_USERNAME)
    public Result<Void> checkUsername(@RequestParam @NotBlank String username) {
        return userService.checkUsername(username);
    }

    @Operation(summary = "检查邮箱")
    @GetMapping(ApiConstants.USER_CHECK_EMAIL)
    public Result<Void> checkEmail(@RequestParam @NotBlank @Email String email) {
        return userService.checkEmail(email);
    }

    @Operation(summary = "注册")
    @PostMapping(ApiConstants.USER_REGISTER)
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @Operation(summary = "登录")
    @PostMapping(ApiConstants.USER_LOGIN)
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @Operation(summary = "发送密码重置验证码")
    @PostMapping(ApiConstants.USER_SEND_RESET_CODE)
    public Result<Void> sendResetCode(@RequestParam @NotBlank @Email String email) {
        return userService.sendResetCode(email);
    }

    @Operation(summary = "重置密码")
    @PostMapping(ApiConstants.USER_RESET_PASSWORD)
    public Result<Void> resetPassword(
            @RequestParam @NotBlank @Email String email,
            @RequestParam @NotBlank String code,
            @RequestParam @NotBlank String newPassword,
            @RequestParam @NotBlank String confirmPassword) {
        return userService.resetPassword(email, code, newPassword, confirmPassword);
    }

    @Operation(summary = "修改密码")
    @PostMapping(ApiConstants.USER_CHANGE_PASSWORD)
    public Result<Void> changePassword(
            @RequestParam @NotBlank String oldPassword,
            @RequestParam @NotBlank String newPassword,
            @RequestParam @NotBlank String confirmPassword) {
        Long userId = UserContext.getUserId();
        return userService.changePassword(userId, oldPassword, newPassword, confirmPassword);
    }
}
