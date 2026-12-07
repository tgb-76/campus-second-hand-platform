package com.campus.market.service;

import com.campus.market.entity.Message;
import com.campus.market.util.SpringContextHolder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** WebSocket 实时私信：ws://host:8080/ws/chat/{userId}
 *  消息 JSON：{"to":目标id,"itemId":物品id,"content":"文本"}，服务端落库后转发 */
@Component
@ServerEndpoint("/ws/chat/{userId}")
public class ChatWebSocketServer {

    private static final Map<Long, Session> ONLINE = new ConcurrentHashMap<>();
    private static final ObjectMapper JSON = new ObjectMapper();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        ONLINE.put(userId, session);
    }

    @OnMessage
    public void onMessage(String raw, Session session, @PathParam("userId") Long userId)
            throws IOException {
        JsonNode node = JSON.readTree(raw);
        Long to = node.get("to").asLong();
        Long itemId = node.has("itemId") ? node.get("itemId").asLong() : null;
        String content = node.get("content").asText();
        MessageService messageService = SpringContextHolder.getBean(MessageService.class);
        Message saved = messageService.save(userId, to, itemId, content);
        String out = JSON.writeValueAsString(Map.of(
                "type", "chat", "from", userId,
                "itemId", itemId == null ? 0 : itemId,
                "content", saved.getContent()));
        Session target = ONLINE.get(to);
        if (target != null && target.isOpen()) {
            target.getBasicRemote().sendText(out);
        } else {
            session.getBasicRemote().sendText(JSON.writeValueAsString(
                    Map.of("type", "offline", "msg", "对方不在线，消息已保存")));
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") Long userId) {
        ONLINE.remove(userId);
    }

    @OnError
    public void onError(Session session, Throwable t) {
        t.printStackTrace();
    }
}
