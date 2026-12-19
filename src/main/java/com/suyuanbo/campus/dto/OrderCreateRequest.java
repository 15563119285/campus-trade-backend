package com.suyuanbo.campus.dto;

import jakarta.validation.constraints.NotNull;

public record OrderCreateRequest(
        @NotNull(message = "商品ID不能为空")
        Long productId,
        String remark
) {
}
