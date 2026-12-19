package com.suyuanbo.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.suyuanbo.campus.common.BusinessException;
import com.suyuanbo.campus.dto.ProductQuery;
import com.suyuanbo.campus.dto.ProductRequest;
import com.suyuanbo.campus.entity.Category;
import com.suyuanbo.campus.entity.Product;
import com.suyuanbo.campus.entity.User;
import com.suyuanbo.campus.mapper.CategoryMapper;
import com.suyuanbo.campus.mapper.ProductMapper;
import com.suyuanbo.campus.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    public ProductService(ProductMapper productMapper,
                          UserMapper userMapper,
                          CategoryMapper categoryMapper) {
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
    }

    public Page<Product> page(ProductQuery query) {
        Page<Product> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like(Product::getTitle, keyword)
                    .or()
                    .like(Product::getDescription, keyword));
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, query.getCategoryId());
        }
        wrapper.eq(Product::getStatus, query.getStatus() == null ? 1 : query.getStatus());
        wrapper.orderByDesc(Product::getCreateTime);

        productMapper.selectPage(page, wrapper);
        enrich(page.getRecords());
        return page;
    }

    public Page<Product> pageMine(Long sellerId, ProductQuery query) {
        Page<Product> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getSellerId, sellerId)
                .orderByDesc(Product::getCreateTime);
        if (query.getStatus() != null) {
            wrapper.eq(Product::getStatus, query.getStatus());
        }
        productMapper.selectPage(page, wrapper);
        enrich(page.getRecords());
        return page;
    }

    public Product detail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }

        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, id)
                .setSql("view_count = view_count + 1"));
        product.setViewCount((product.getViewCount() == null ? 0 : product.getViewCount()) + 1);
        enrich(List.of(product));
        return product;
    }

    public Product create(Long sellerId, ProductRequest request) {
        validateCategory(request.categoryId());

        Product product = new Product();
        product.setSellerId(sellerId);
        product.setCategoryId(request.categoryId());
        product.setTitle(request.title().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setOriginalPrice(request.originalPrice());
        product.setImages(request.images());
        product.setStatus(1);
        product.setViewCount(0);
        productMapper.insert(product);
        return detail(product.getId());
    }

    public Product update(Long sellerId, Long id, ProductRequest request) {
        Product product = getOwnedProduct(sellerId, id);
        validateCategory(request.categoryId());

        product.setCategoryId(request.categoryId());
        product.setTitle(request.title().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setOriginalPrice(request.originalPrice());
        product.setImages(request.images());
        productMapper.updateById(product);
        return detail(id);
    }

    public void updateStatus(Long sellerId, Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不合法，仅支持下架(0)或重新上架(1)");
        }
        Product product = getOwnedProduct(sellerId, id);
        if (product.getStatus() != null && product.getStatus() == 2) {
            throw new BusinessException("已成交商品不能重新上架");
        }
        product.setStatus(status);
        productMapper.updateById(product);
    }

    public Product getOwnedProduct(Long sellerId, Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        if (!sellerId.equals(product.getSellerId())) {
            throw new BusinessException(403, "只能操作自己发布的商品");
        }
        return product;
    }

    private void validateCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || category.getStatus() == null || category.getStatus() != 1) {
            throw new BusinessException("商品分类不存在或已停用");
        }
    }

    private void enrich(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return;
        }

        Set<Long> userIds = products.stream().map(Product::getSellerId).collect(Collectors.toSet());
        Set<Long> categoryIds = products.stream().map(Product::getCategoryId).collect(Collectors.toSet());

        Map<Long, String> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : userMapper.selectList(new LambdaQueryWrapper<User>().in(User::getId, userIds))
                .stream()
                .collect(Collectors.toMap(User::getId,
                        u -> StringUtils.hasText(u.getNickname()) ? u.getNickname() : u.getUsername()));

        Map<Long, String> categoryMap = categoryIds.isEmpty() ? Collections.emptyMap()
                : categoryMapper.selectList(new LambdaQueryWrapper<Category>().in(Category::getId, categoryIds))
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        for (Product product : products) {
            product.setSellerName(userMap.get(product.getSellerId()));
            product.setCategoryName(categoryMap.get(product.getCategoryId()));
        }
    }
}
