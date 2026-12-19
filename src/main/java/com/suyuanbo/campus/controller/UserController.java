package com.suyuanbo.campus.controller;

import com.suyuanbo.campus.common.Result;
import com.suyuanbo.campus.dto.PasswordUpdateRequest;
import com.suyuanbo.campus.dto.UserUpdateRequest;
import com.suyuanbo.campus.entity.User;
import com.suyuanbo.campus.security.UserContext;
import com.suyuanbo.campus.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public Result<User> me() {
        return Result.success(userService.getById(UserContext.getUserId()));
    }

    @PutMapping("/me")
    public Result<User> updateMe(@RequestBody UserUpdateRequest request) {
        return Result.success(userService.updateProfile(UserContext.getUserId(), request));
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@Valid @RequestBody PasswordUpdateRequest request) {
        userService.updatePassword(UserContext.getUserId(), request);
        return Result.success();
    }
}
