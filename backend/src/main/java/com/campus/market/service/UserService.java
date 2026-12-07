package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.market.entity.User;
import com.campus.market.mapper.UserMapper;
import com.campus.market.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/** 用户服务：注册（BCrypt 加密）、登录（签发 JWT） */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public User register(String studentNo, String nickname, String password, String phone) {
        Long cnt = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getStudentNo, studentNo));
        if (cnt > 0) throw new IllegalArgumentException("该学号已注册");
        User u = new User();
        u.setStudentNo(studentNo);
        u.setNickname(nickname);
        u.setPassword(encoder.encode(password));
        u.setPhone(phone);
        u.setRole(0);
        u.setStatus(0);
        userMapper.insert(u);
        u.setPassword(null);
        return u;
    }

    /** 登录成功返回 token 与用户信息（不回传密码） */
    public Map<String, Object> login(String studentNo, String password) {
        User u = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getStudentNo, studentNo));
        if (u == null || !encoder.matches(password, u.getPassword())) {
            throw new IllegalArgumentException("学号或密码错误");
        }
        if (u.getStatus() != 0) throw new IllegalStateException("账号已被封禁，请联系管理员");
        Map<String, Object> m = new HashMap<>();
        m.put("token", jwtUtil.createToken(u.getId(), u.getRole()));
        m.put("userId", u.getId());
        m.put("nickname", u.getNickname());
        m.put("role", u.getRole());
        return m;
    }
}
