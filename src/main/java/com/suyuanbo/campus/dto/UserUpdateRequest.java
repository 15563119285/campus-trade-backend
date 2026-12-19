package com.suyuanbo.campus.dto;

public record UserUpdateRequest(
        String nickname,
        String phone,
        String avatar
) {
}
