package com.campus.market.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.market.common.Result;
import com.campus.market.entity.Item;
import com.campus.market.mapper.ItemMapper;
import com.campus.market.service.ItemService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/** 物品接口：发布 / 检索 / 详情 / 我的发布 / 上下架 */
@RestController
@RequestMapping("/api/item")
public class ItemController {

    private final ItemService itemService;
    private final ItemMapper itemMapper;

    public ItemController(ItemService itemService, ItemMapper itemMapper) {
        this.itemService = itemService;
        this.itemMapper = itemMapper;
    }

    @PostMapping("/publish")
    public Result<String> publish(@RequestBody Item item, HttpServletRequest req) {
        item.setSellerId((Long) req.getAttribute("userId"));
        return Result.ok(itemService.publish(item));
    }

    @GetMapping("/search")
    public Result<Page<Item>> search(@RequestParam(required = false) Long categoryId,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Double minPrice,
                                     @RequestParam(required = false) Double maxPrice,
                                     @RequestParam(defaultValue = "1") int pageNum,
                                     @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(itemService.search(categoryId, keyword, minPrice, maxPrice, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Item> detail(@PathVariable Long id) {
        return Result.ok(itemMapper.selectById(id));
    }

    /** 我的发布（含各状态） */
    @GetMapping("/my")
    public Result<?> my(HttpServletRequest req) {
        return Result.ok(itemMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Item>()
                        .eq(Item::getSellerId, (Long) req.getAttribute("userId"))
                        .orderByDesc(Item::getPublishTime)));
    }

    /** 自己下架 */
    @PostMapping("/{id}/off")
    public Result<?> off(@PathVariable Long id, HttpServletRequest req) {
        Item item = itemMapper.selectById(id);
        if (item == null || !item.getSellerId().equals(req.getAttribute("userId"))) {
            return Result.fail("无权操作");
        }
        item.setStatus(2);
        itemMapper.updateById(item);
        return Result.ok(null);
    }
}
