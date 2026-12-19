package com.suyuanbo.campus.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.suyuanbo.campus.common.Result;
import com.suyuanbo.campus.dto.ProductQuery;
import com.suyuanbo.campus.dto.ProductRequest;
import com.suyuanbo.campus.entity.Product;
import com.suyuanbo.campus.security.UserContext;
import com.suyuanbo.campus.service.ProductService;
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
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Result<Page<Product>> page(ProductQuery query) {
        return Result.success(productService.page(query));
    }

    @GetMapping("/mine")
    public Result<Page<Product>> mine(ProductQuery query) {
        return Result.success(productService.pageMine(UserContext.getUserId(), query));
    }

    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return Result.success(productService.detail(id));
    }

    @PostMapping
    public Result<Product> create(@Valid @RequestBody ProductRequest request) {
        return Result.success(productService.create(UserContext.getUserId(), request));
    }

    @PutMapping("/{id}")
    public Result<Product> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return Result.success(productService.update(UserContext.getUserId(), id, request));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        productService.updateStatus(UserContext.getUserId(), id, status);
        return Result.success();
    }
}
