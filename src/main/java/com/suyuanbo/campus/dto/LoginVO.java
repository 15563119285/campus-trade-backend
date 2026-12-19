package com.suyuanbo.campus.dto;

import com.suyuanbo.campus.entity.User;

public record LoginVO(String token, User user) {
}
