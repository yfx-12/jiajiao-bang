package com.jiajiao.jiajiaobang.mapper;

import com.jiajiao.jiajiaobang.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM user WHERE phone = #{phone}")
    User findByPhone(@Param("phone") String phone);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(@Param("id") Integer id);

    @Insert("INSERT INTO user (role, username, password, phone, email, status) VALUES (#{role}, #{username}, #{password}, #{phone}, #{email}, -1)")
    int insert(User user);

    @Select("SELECT * FROM user WHERE status = #{status}")
    List<User> findByStatus(@Param("status") Integer status);

    @Update("UPDATE user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM user")
    int countAll();

    @Select("SELECT COUNT(*) FROM user WHERE status = #{status}")
    int countByStatus(@Param("status") Integer status);

    @Select("SELECT * FROM user")
    List<User> findAll();

    // 在 UserMapper.java 中添加以下方法

    @Update("UPDATE user SET username = #{username}, phone = #{phone} WHERE id = #{id}")
    int updateUsernameAndPhone(@Param("id") Integer id, @Param("username") String username, @Param("phone") String phone);

    @Update("UPDATE user SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Integer id, @Param("password") String password);
}