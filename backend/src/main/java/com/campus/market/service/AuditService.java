package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.market.entity.AuditRecord;
import com.campus.market.entity.Item;
import com.campus.market.mapper.AuditRecordMapper;
import com.campus.market.mapper.ItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 审核服务：管理员人工复核，动作写 audit_record 可追溯 */
@Service
public class AuditService {

    private final ItemMapper itemMapper;
    private final AuditRecordMapper auditRecordMapper;

    public AuditService(ItemMapper itemMapper, AuditRecordMapper auditRecordMapper) {
        this.itemMapper = itemMapper;
        this.auditRecordMapper = auditRecordMapper;
    }

    public List<Item> pending() {
        return itemMapper.selectList(new LambdaQueryWrapper<Item>()
                .eq(Item::getStatus, 0).orderByDesc(Item::getPublishTime));
    }

    /** result: 1通过(置1在售) 2驳回(置3驳回) */
    @Transactional
    public void audit(Long itemId, Long auditorId, int result, String reason) {
        Item item = itemMapper.selectById(itemId);
        if (item == null || item.getStatus() != 0) {
            throw new IllegalStateException("物品不存在或不在待审核状态");
        }
        item.setStatus(result == 1 ? 1 : 3);
        itemMapper.updateById(item);
        AuditRecord r = new AuditRecord();
        r.setItemId(itemId);
        r.setAuditorId(auditorId);
        r.setResult(result);
        r.setReason(reason);
        auditRecordMapper.insert(r);
    }

    /** 管理员强制下架 */
    public void offShelf(Long itemId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) throw new IllegalArgumentException("物品不存在");
        item.setStatus(2);
        itemMapper.updateById(item);
    }
}
