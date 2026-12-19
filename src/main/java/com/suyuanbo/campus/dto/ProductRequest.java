package com.suyuanbo.campus.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "商品标题不能为空")
        String title,

        String description,

        @NotNull(message = "分类不能为空")
        Long categoryId,

        @NotNull(message = "价格不能为空")
        @DecimalMin(value = "0.01", message = "价格必须大于 0")
        BigDecimal price,

        BigDecimal originalPrice,
        String images
) {
}
