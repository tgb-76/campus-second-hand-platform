package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.campus.market.entity.Item;
import com.campus.market.entity.Orders;
import com.campus.market.mapper.ItemMapper;
import com.campus.market.mapper.OrdersMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

/** 订单服务：状态机事务化交易管理
 *  0待确认 →(卖家确认) 1进行中 →(完成) 2已完成；0/1 →(取消) 3已取消 */
@Service
public class OrderService {

    private final OrdersMapper ordersMapper;
    private final ItemMapper itemMapper;

    private static final ObjectMapper JSON = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
            .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public OrderService(OrdersMapper ordersMapper, ItemMapper itemMapper) {
        this.ordersMapper = ordersMapper;
        this.itemMapper = itemMapper;
    }

    /** 下单：仅"在售"可下单，条件更新（乐观锁语义）防超卖，下单后锁定物品 */
    @Transactional
    public Orders placeOrder(Long buyerId, Long itemId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null || item.getStatus() != 1) {
            throw new IllegalStateException("物品不可购买（不在售状态）");
        }
        if (item.getSellerId().equals(buyerId)) {
            throw new IllegalStateException("不能购买自己发布的物品");
        }
        int rows = itemMapper.update(null, new LambdaUpdateWrapper<Item>()
                .eq(Item::getId, itemId).eq(Item::getStatus, 1)
                .set(Item::getStatus, 2));
        if (rows == 0) throw new IllegalStateException("手慢了，物品已被下单");
        Orders o = new Orders();
        o.setBuyerId(buyerId);
        o.setSellerId(item.getSellerId());
        o.setItemId(itemId);
        o.setAmount(item.getPrice());
        o.setStatus(0);
        ordersMapper.insert(o);
        return o;
    }

    @Transactional
    public void confirm(Long orderId, Long operatorId) {
        Orders o = mustGet(orderId, operatorId);
        if (o.getStatus() != 0) throw new IllegalStateException("当前状态不允许确认");
        o.setStatus(1);
        ordersMapper.updateById(o);
    }

    @Transactional
    public void finish(Long orderId, Long operatorId) {
        Orders o = mustGet(orderId, operatorId);
        if (o.getStatus() != 1) throw new IllegalStateException("当前状态不允许完成");
        o.setStatus(2);
        o.setFinishTime(LocalDateTime.now());
        ordersMapper.updateById(o);
        Item item = itemMapper.selectById(o.getItemId());
        item.setStatus(2);
        itemMapper.updateById(item);
    }

    @Transactional
    public void cancel(Long orderId, Long operatorId) {
        Orders o = mustGet(orderId, operatorId);
        if (o.getStatus() == 2 || o.getStatus() == 3) {
            throw new IllegalStateException("订单已是终态，不可取消");
        }
        o.setStatus(3);
        ordersMapper.updateById(o);
        Item item = itemMapper.selectById(o.getItemId());
        item.setStatus(1);
        itemMapper.updateById(item);
    }

    /** 我参与的订单：buyer=我 或 seller=我，附带物品标题便于列表展示 */
    public List<Map<String, Object>> my(Long userId) {
        List<Orders> list = ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .and(w -> w.eq(Orders::getBuyerId, userId).or().eq(Orders::getSellerId, userId))
                .orderByDesc(Orders::getCreateTime));
        List<Map<String, Object>> res = new java.util.ArrayList<>();
        for (Orders o : list) {
            Map<String, Object> m = JSON.convertValue(o,
                    new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() { });
            Item it = itemMapper.selectById(o.getItemId());
            m.put("itemTitle", it == null ? "物品已删除" : it.getTitle());
            m.put("price", o.getAmount());
            res.add(m);
        }
        return res;
    }

    private Orders mustGet(Long orderId, Long operatorId) {
        Orders o = ordersMapper.selectById(orderId);
        if (o == null) throw new IllegalArgumentException("订单不存在");
        if (!o.getBuyerId().equals(operatorId) && !o.getSellerId().equals(operatorId)) {
            throw new SecurityException("无权操作该订单");
        }
        return o;
    }
}
