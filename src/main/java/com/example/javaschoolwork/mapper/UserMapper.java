package com.example.javaschoolwork.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.javaschoolwork.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserMapper extends BaseMapper<User> {

    @Select("Select id,username,password,nickname,create_time from user where username = #{userName}")
    public User SelectByUserName(@Param("userName")String userName);

}
