package com.yuemo.knowledge.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuemo.knowledge.dto.LoginRequest;
import com.yuemo.knowledge.dto.RegisterRequest;
import com.yuemo.knowledge.entity.User;
import com.yuemo.knowledge.mapper.UserMapper;
import com.yuemo.knowledge.security.CustomUserDetails;
import com.yuemo.knowledge.service.UserService;
import com.yuemo.knowledge.util.JwtUtil;
import com.yuemo.knowledge.vo.LoginVO;
import com.yuemo.knowledge.vo.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final StringRedisTemplate redisTemplate;
    private final JavaMailSender mailSender;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    private static final String CODE_PREFIX = "email:code:";
    private static final long CODE_EXPIRE = 15;

    @Override
    public Result<Void> sendCode(String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.error("邮箱已被注册");
        }

        String code = RandomUtil.randomNumbers(6);
        String key = CODE_PREFIX + email;
        redisTemplate.opsForValue().set(key, code, CODE_EXPIRE, TimeUnit.MINUTES);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("your_email@qq.com");
            message.setTo(email);
            message.setSubject("知识网站注册验证码");
            message.setText("您的验证码是：" + code + "，有效期15分钟，请勿泄露。");
            mailSender.send(message);
            return Result.success("验证码已发送至您的邮箱，请及时查看", null);
        } catch (Exception e) {
            log.error("邮件发送失败: {}", e.getMessage());
            return Result.error("验证码发送失败，请重新尝试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return Result.error("两次密码输入不一致");
        }

        String key = CODE_PREFIX + request.getEmail();
        String cachedCode = redisTemplate.opsForValue().get(key);
        if (cachedCode == null) {
            return Result.error("验证码已失效，请重新获取");
        }
        if (!cachedCode.equals(request.getCode())) {
            return Result.error("验证码错误");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.error("用户名已被占用");
        }

        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, request.getEmail());
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.error("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus(1);
        userMapper.insert(user);

        redisTemplate.delete(key);
        return Result.success("注册成功", null);
    }

    @Override
    public Result<LoginVO> login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getAccount(), request.getPassword())
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            Long userId = userDetails.getUserId();

            String token = jwtUtil.generateToken(userId);
            LoginVO vo = LoginVO.builder()
                    .token(token)
                    .userId(userId)
                    .username(userDetails.getUsername())
                    .email(userDetails.getEmail())
                    .build();

            return Result.success("登录成功", vo);
        } catch (UsernameNotFoundException e) {
            return Result.error(e.getMessage());
        } catch (BadCredentialsException e) {
            return Result.error("密码错误");
        }
    }

    @Override
    public Result<Void> changePassword(Long userId, String oldPassword, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            return Result.error("两次密码输入不一致");
        }

        if (!validatePassword(newPassword)) {
            return Result.error("密码长度8-20位，必须包含字母、数字和特殊字符");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);

        log.info("用户密码修改成功，userId: {}", userId);
        return Result.success("密码修改成功", null);
    }

    @Override
    public Result<Void> sendResetCode(String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        if (userMapper.selectCount(wrapper) == 0) {
            return Result.error("邮箱未注册");
        }

        String code = RandomUtil.randomNumbers(6);
        String key = CODE_PREFIX + email;
        redisTemplate.opsForValue().set(key, code, CODE_EXPIRE, TimeUnit.MINUTES);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("your_email@qq.com");
            message.setTo(email);
            message.setSubject("知识网站密码重置验证码");
            message.setText("您的密码重置验证码是：" + code + "，有效期15分钟，请勿泄露。");
            mailSender.send(message);
            return Result.success("验证码已发送至您的邮箱，请及时查看", null);
        } catch (Exception e) {
            log.error("邮件发送失败: {}", e.getMessage());
            return Result.error("验证码发送失败，请重新尝试");
        }
    }

    @Override
    public Result<Void> resetPassword(String email, String code, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            return Result.error("两次密码输入不一致");
        }

        if (!validatePassword(newPassword)) {
            return Result.error("密码长度8-20位，必须包含字母、数字和特殊字符");
        }

        String key = CODE_PREFIX + email;
        String cachedCode = redisTemplate.opsForValue().get(key);
        if (cachedCode == null) {
            return Result.error("验证码已失效，请重新获取");
        }
        if (!cachedCode.equals(code)) {
            return Result.error("验证码错误");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            return Result.error("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);

        redisTemplate.delete(key);
        log.info("用户密码重置成功，userId: {}", user.getId());
        return Result.success("密码重置成功", null);
    }

    private boolean validatePassword(String password) {
        return password.length() >= 8 && password.length() <= 20
                && password.matches("^(?=.*[a-zA-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':,.<>?]).+$");
    }

    @Override
    public Result<Void> checkUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.error("用户名已被占用");
        }
        return Result.success("用户名可用", null);
    }

    @Override
    public Result<Void> checkEmail(String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.error("邮箱已被注册");
        }
        return Result.success("邮箱可用", null);
    }
}
