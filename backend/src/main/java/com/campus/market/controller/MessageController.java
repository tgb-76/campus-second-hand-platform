package com.campus.market.controller;

import com.campus.market.common.Result;
import com.campus.market.service.MessageService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/** 私信接口：会话列表 / 会话记录（实时收发走 WebSocket） */
@RestController
@RequestMapping("/api/message")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/contacts")
    public Result<?> contacts(HttpServletRequest req) {
        return Result.ok(messageService.contacts((Long) req.getAttribute("userId")));
    }

    @GetMapping("/conversation")
    public Result<?> conversation(@RequestParam Long otherId, HttpServletRequest req) {
        return Result.ok(messageService.conversation((Long) req.getAttribute("userId"), otherId));
    }
}
