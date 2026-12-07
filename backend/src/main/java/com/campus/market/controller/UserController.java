package com.campus.market.controller;

import com.campus.market.common.Result;
import com.campus.market.entity.User;
import com.campus.market.mapper.UserMapper;
import com.campus.market.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/** 用户接口：注册 / 登录 / 个人信息 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, String> body) {
        return Result.ok(userService.register(body.get("studentNo"), body.get("nickname"),
                body.get("password"), body.get("phone")));
    }

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body) {
        return Result.ok(userService.login(body.get("studentNo"), body.get("password")));
    }

    @GetMapping("/me")
    public Result<?> me(HttpServletRequest req) {
        Long uid = (Long) req.getAttribute("userId");
        User u = userMapper.selectById(uid);
        u.setPassword(null);
        return Result.ok(u);
    }
}
