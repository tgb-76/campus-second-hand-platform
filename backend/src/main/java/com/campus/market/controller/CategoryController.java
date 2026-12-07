package com.campus.market.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.market.common.Result;
import com.campus.market.entity.Category;
import com.campus.market.mapper.CategoryMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

/** 分类接口（Redis 缓存 10 分钟，缓存分类列表——Redis 的用途之一） */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryMapper categoryMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public CategoryController(CategoryMapper categoryMapper, RedisTemplate<String, Object> redisTemplate) {
        this.categoryMapper = categoryMapper;
        this.redisTemplate = redisTemplate;
    }

    @SuppressWarnings("unchecked")
    @GetMapping("/list")
    public Result<List<Category>> list() {
        String key = "category:list";
        try {
            Object cached = redisTemplate.opsForValue().get(key);
            if (cached instanceof List && !((List<?>) cached).isEmpty()) {
                return Result.ok((List<Category>) cached);
            }
        } catch (Exception ignored) { }
        List<Category> list = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
        try {
            redisTemplate.opsForValue().set(key, list, Duration.ofMinutes(10));
        } catch (Exception ignored) { }
        return Result.ok(list);
    }
}
