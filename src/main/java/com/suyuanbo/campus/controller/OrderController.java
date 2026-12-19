package com.suyuanbo.campus.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.suyuanbo.campus.common.Result;
import com.suyuanbo.campus.dto.OrderCreateRequest;
import com.suyuanbo.campus.entity.TradeOrder;
import com.suyuanbo.campus.security.UserContext;
import com.suyuanbo.campus.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Result<TradeOrder> create(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.create(UserContext.getUserId(), request));
    }

    @GetMapping
    public Result<Page<TradeOrder>> page(
            @RequestParam(defaultValue = "buyer") String role,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.page(UserContext.getUserId(), role, page, size, status));
    }

    @GetMapping("/{id}")
    public Result<TradeOrder> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        orderService.complete(UserContext.getUserId(), id);
        return Result.success();
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(UserContext.getUserId(), id);
        return Result.success();
    }
}
