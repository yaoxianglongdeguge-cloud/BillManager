package com.example.javaschoolwork.userlogin.service;

import com.example.javaschoolwork.infra.Result;
import com.example.javaschoolwork.entity.User;

public interface UserService {

    public Result Register(User user);

    public Result Login(String userName,String password);

}
