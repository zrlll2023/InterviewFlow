package com.interviewflow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interviewflow.common.BusinessException;
import com.interviewflow.config.JwtUtil;
import com.interviewflow.dto.LoginRequest;
import com.interviewflow.dto.LoginResponse;
import com.interviewflow.dto.RegisterRequest;
import com.interviewflow.entity.TbUser;
import com.interviewflow.mapper.TbUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserService {

    private final TbUserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(TbUserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        TbUser user = userMapper.selectOne(
                new LambdaQueryWrapper<TbUser>().eq(TbUser::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("登录失败: username={}", request.getUsername());
            throw new BusinessException("用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());
        LoginResponse response = new LoginResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setToken(token);
        return response;
    }

    public LoginResponse register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<TbUser>().eq(TbUser::getUsername, request.getUsername()));
        if (count > 0) {
            log.warn("注册失败-用户名已存在: username={}", request.getUsername());
            throw new BusinessException("用户名已存在");
        }
        TbUser user = new TbUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        userMapper.insert(user);
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        log.info("用户注册成功: userId={}, username={}", user.getId(), user.getUsername());
        LoginResponse response = new LoginResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setToken(token);
        return response;
    }
}
