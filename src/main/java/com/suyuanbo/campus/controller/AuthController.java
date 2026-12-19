package com.suyuanbo.campus.controller;

import com.suyuanbo.campus.common.Result;
import com.suyuanbo.campus.dto.LoginRequest;
import com.suyuanbo.campus.dto.LoginVO;
import com.suyuanbo.campus.dto.RegisterRequest;
import com.suyuanbo.campus.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/captcha")
    public Result<Map<String, String>> captcha() {
        String key = UUID.randomUUID().toString().replace("-", "");
        String code = String.valueOf(ThreadLocalRandom.current().nextInt(1000, 10000));
        userService.cacheCaptcha(key, code);

        // 学习演示环境直接返回验证码；生产环境应只返回图片，不能把 code 返回给前端。
        return Result.success(Map.of("captchaKey", key, "code", code));
    }

    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }
}
