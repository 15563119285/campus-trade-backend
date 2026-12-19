package com.suyuanbo.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.suyuanbo.campus.common.BusinessException;
import com.suyuanbo.campus.dto.LoginRequest;
import com.suyuanbo.campus.dto.LoginVO;
import com.suyuanbo.campus.dto.PasswordUpdateRequest;
import com.suyuanbo.campus.dto.RegisterRequest;
import com.suyuanbo.campus.dto.UserUpdateRequest;
import com.suyuanbo.campus.entity.User;
import com.suyuanbo.campus.mapper.UserMapper;
import com.suyuanbo.campus.security.JwtUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper,
                       StringRedisTemplate redisTemplate,
                       JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
        this.jwtUtil = jwtUtil;
    }

    public LoginVO register(RegisterRequest request) {
        if (!StringUtils.hasText(request.captchaKey()) || !StringUtils.hasText(request.captchaCode())) {
            throw new BusinessException("请先获取并填写验证码");
        }

        String captchaKey = "captcha:" + request.captchaKey();
        String cachedCode = redisTemplate.opsForValue().get(captchaKey);
        if (cachedCode == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!cachedCode.equals(request.captchaCode().trim())) {
            throw new BusinessException("验证码错误");
        }
        redisTemplate.delete(captchaKey);

        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.username()));
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.username().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setNickname(StringUtils.hasText(request.nickname()) ? request.nickname().trim() : request.username());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);

        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginVO(token, user);
    }

    public LoginVO login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.username().trim()));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(403, "账号已被禁用");
        }

        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginVO(token, user);
    }

    public User getById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    public User updateProfile(Long userId, UserUpdateRequest request) {
        User user = getById(userId);
        if (StringUtils.hasText(request.nickname())) {
            user.setNickname(request.nickname().trim());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone().trim());
        }
        if (request.avatar() != null) {
            user.setAvatar(request.avatar().trim());
        }
        userMapper.updateById(user);
        return user;
    }

    public void updatePassword(Long userId, PasswordUpdateRequest request) {
        User user = getById(userId);
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userMapper.updateById(user);
    }

    public void cacheCaptcha(String key, String code) {
        redisTemplate.opsForValue().set("captcha:" + key, code, Duration.ofMinutes(5));
    }
}
