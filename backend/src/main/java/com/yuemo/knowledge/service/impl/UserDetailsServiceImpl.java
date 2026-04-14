package com.yuemo.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuemo.knowledge.entity.User;
import com.yuemo.knowledge.mapper.UserMapper;
import com.yuemo.knowledge.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String account) throws UsernameNotFoundException {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, account)
                .or()
                .eq(User::getEmail, account);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new UsernameNotFoundException("账号不存在");
        }

        if (user.getStatus() != 1) {
            throw new UsernameNotFoundException("账号未激活，请先通过邮箱验证完成注册");
        }

        return new CustomUserDetails(user.getId(), user.getUsername(), user.getPassword(), user.getEmail());
    }
}
