package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.market.entity.Item;
import com.campus.market.mapper.ItemMapper;
import com.campus.market.util.SensitiveWordFilter;
import org.springframework.stereotype.Service;

/** 物品服务：发布（DFA 敏感词预检）、多条件组合检索 */
@Service
public class ItemService {

    private final ItemMapper itemMapper;
    private final SensitiveWordFilter sensitiveWordFilter;

    public ItemService(ItemMapper itemMapper, SensitiveWordFilter sensitiveWordFilter) {
        this.itemMapper = itemMapper;
        this.sensitiveWordFilter = sensitiveWordFilter;
    }

    /** 发布闲置：敏感词命中直接驳回，否则进入待审核队列 */
    public String publish(Item item) {
        if (sensitiveWordFilter.hasSensitiveWord(item.getTitle())
                || sensitiveWordFilter.hasSensitiveWord(item.getDescription())) {
            item.setStatus(3);
            itemMapper.insert(item);
            return "内容包含敏感词，已驳回，请修改后重新发布";
        }
        item.setStatus(0);
        itemMapper.insert(item);
        return "发布成功，等待管理员审核";
    }

    /** 分类 + 关键词 + 价格区间的组合检索（仅在售） */
    public Page<Item> search(Long categoryId, String keyword,
                             Double minPrice, Double maxPrice, int pageNum, int pageSize) {
        LambdaQueryWrapper<Item> qw = new LambdaQueryWrapper<Item>()
                .eq(Item::getStatus, 1)
                .eq(categoryId != null, Item::getCategoryId, categoryId)
                .like(keyword != null && !keyword.isEmpty(), Item::getTitle, keyword)
                .ge(minPrice != null, Item::getPrice, minPrice)
                .le(maxPrice != null, Item::getPrice, maxPrice)
                .orderByDesc(Item::getPublishTime);
        return itemMapper.selectPage(new Page<>(pageNum, pageSize), qw);
    }
}
