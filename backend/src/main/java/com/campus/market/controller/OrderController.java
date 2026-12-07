package com.campus.market.controller;

import com.campus.market.common.Result;
import com.campus.market.service.OrderService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/** 订单接口：下单 / 确认 / 完成 / 取消 / 我的订单 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place")
    public Result<?> place(@RequestParam Long itemId, HttpServletRequest req) {
        return Result.ok(orderService.placeOrder((Long) req.getAttribute("userId"), itemId));
    }

    @PostMapping("/{id}/confirm")
    public Result<?> confirm(@PathVariable Long id, HttpServletRequest req) {
        orderService.confirm(id, (Long) req.getAttribute("userId"));
        return Result.ok(null);
    }

    @PostMapping("/{id}/finish")
    public Result<?> finish(@PathVariable Long id, HttpServletRequest req) {
        orderService.finish(id, (Long) req.getAttribute("userId"));
        return Result.ok(null);
    }

    @PostMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id, HttpServletRequest req) {
        orderService.cancel(id, (Long) req.getAttribute("userId"));
        return Result.ok(null);
    }

    @GetMapping("/my")
    public Result<?> my(HttpServletRequest req) {
        return Result.ok(orderService.my((Long) req.getAttribute("userId")));
    }
}
