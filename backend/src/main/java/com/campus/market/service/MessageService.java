package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.market.entity.Message;
import com.campus.market.mapper.MessageMapper;
import com.campus.market.util.SensitiveWordFilter;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/** 私信服务：落库（敏感词过滤）、会话记录、会话列表 */
@Service
public class MessageService {

    private final MessageMapper messageMapper;
    private final SensitiveWordFilter filter;

    public MessageService(MessageMapper messageMapper, SensitiveWordFilter filter) {
        this.messageMapper = messageMapper;
        this.filter = filter;
    }

    public Message save(Long fromId, Long toId, Long itemId, String content) {
        Message m = new Message();
        m.setFromId(fromId);
        m.setToId(toId);
        m.setItemId(itemId);
        m.setContent(filter.filter(content));
        m.setIsRead(0);
        messageMapper.insert(m);
        return m;
    }

    public List<Message> conversation(Long uid, Long otherId) {
        return messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .and(w -> w.eq(Message::getFromId, uid).eq(Message::getToId, otherId))
                .or(w -> w.eq(Message::getFromId, otherId).eq(Message::getToId, uid))
                .orderByAsc(Message::getSendTime));
    }

    /** 会话列表：与我有往来的对方用户id */
    public List<Long> contacts(Long uid) {
        QueryWrapper<Message> qw = new QueryWrapper<>();
        qw.select("DISTINCT IF(from_id=" + uid + ", to_id, from_id) AS other")
          .and(w -> w.eq("from_id", uid).or().eq("to_id", uid));
        return messageMapper.selectMaps(qw).stream()
                .map(m -> ((Number) m.get("other")).longValue())
                .collect(Collectors.toList());
    }
}
