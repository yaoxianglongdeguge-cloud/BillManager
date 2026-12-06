package com.example.javaschoolwork.userlogin.controller;

import com.example.javaschoolwork.entity.User;
import com.example.javaschoolwork.infra.Result;
import com.example.javaschoolwork.userlogin.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    UserService userService;

    @PostMapping("/register")
    public Result register(@RequestBody Map<String, String> req) {
        String username = req.get("username");
        String password = req.get("password");
        String nickname = req.get("nickname");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return Result.fail("账号和密码不能为空");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setNickname(nickname);

        return userService.Register(user);
    }

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> req) {
        String username = req.get("username");
        String password = req.get("password");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return Result.fail("账号和密码不能为空");
        }

        return userService.Login(username, password);
    }

}
