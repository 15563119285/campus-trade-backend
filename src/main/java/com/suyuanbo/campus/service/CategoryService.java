package com.suyuanbo.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.suyuanbo.campus.entity.Category;
import com.suyuanbo.campus.mapper.CategoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;

@Service
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);
    private static final String CACHE_KEY = "cache:categories:enabled";

    private final CategoryMapper categoryMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public CategoryService(CategoryMapper categoryMapper,
                           StringRedisTemplate redisTemplate,
                           ObjectMapper objectMapper) {
        this.categoryMapper = categoryMapper;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public List<Category> listEnabled() {
        try {
            String cached = redisTemplate.opsForValue().get(CACHE_KEY);
            if (StringUtils.hasText(cached)) {
                return objectMapper.readValue(cached, new TypeReference<List<Category>>() {
                });
            }
        } catch (Exception ex) {
            log.warn("读取分类缓存失败，降级查询数据库：{}", ex.getMessage());
        }

        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId));

        try {
            redisTemplate.opsForValue().set(CACHE_KEY, objectMapper.writeValueAsString(categories),
                    Duration.ofMinutes(30));
        } catch (Exception ex) {
            log.warn("写入分类缓存失败：{}", ex.getMessage());
        }
        return categories;
    }
}
