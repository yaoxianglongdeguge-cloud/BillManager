package com.example.javaschoolwork.mapper;

import com.example.javaschoolwork.entity.UserProfile;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserProfileMapper {


    @Select("SELECT `value` FROM user_profile WHERE user_id = #{userId} AND key_name = #{key}")
    String findValue(@Param("userId") Long userId, @Param("key") String key);


    @Select("SELECT * FROM user_profile WHERE user_id = #{userId}")
    List<UserProfile> selectByUserId(@Param("userId") Long userId);

    @Insert("""
            INSERT INTO user_profile (user_id, key_name, `value`)
            VALUES (#{userId}, #{key}, #{value})
            ON DUPLICATE KEY UPDATE `value` = VALUES(`value`)
            """)
    int upsert(@Param("userId") Long userId,
               @Param("key") String key,
               @Param("value") String value);

    @Delete("DELETE FROM user_profile WHERE user_id = #{userId} AND key_name = #{key}")
    int deleteByKey(@Param("userId") Long userId, @Param("key") String key);
}