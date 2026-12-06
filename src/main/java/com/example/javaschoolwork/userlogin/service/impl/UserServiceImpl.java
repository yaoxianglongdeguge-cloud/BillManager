package com.example.javaschoolwork.userlogin.service.impl;

import com.example.javaschoolwork.infra.JWTUtil;
import com.example.javaschoolwork.infra.Result;
import com.example.javaschoolwork.entity.User;
import com.example.javaschoolwork.mapper.UserMapper;
import com.example.javaschoolwork.userlogin.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    UserMapper userMapper;

    @Autowired
    JWTUtil jwtUtil;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public Result Register(User user){
        if(user == null){
            return Result.fail("无用户信息");
        }

        String userName = user.getUsername();
        String password = user.getPassword();
        String nickName = user.getNickname();

        if(userName == null || userName.isEmpty()){
            return Result.fail("没有指定用户名");
        }

        if(password == null || password.isEmpty()){
            return Result.fail("没有指定密码");
        }

        if(nickName == null || nickName.isEmpty()){
            nickName = "shanda";
        }

        User user1 = userMapper.SelectByUserName(userName);

        if(user1 != null){
            return Result.fail("用户已存在");
        }

        user.setPassword(encoder.encode(password));

        user.setCreateTime(LocalDateTime.now());

        userMapper.insert(user);

        return Result.ok("注册成功");
    }

    public Result Login(String userName,String password){
        if(userName == null || userName.isEmpty() || password == null || password.isEmpty()){
            return Result.fail("登录信息不全");
        }

        User user = userMapper.SelectByUserName(userName);

        if(user == null){
            return Result.fail("用户不存在");
        }

        if(!encoder.matches(password,user.getPassword())){
            return Result.fail("密码错误");
        }

        Long userId = user.getId();

        String token = jwtUtil.GenerateToken(userId);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token); // 重点：把令牌交给前端
        data.put("userId", user.getId());
        data.put("nickname", user.getNickname());

        return Result.ok(data);

    }

}
