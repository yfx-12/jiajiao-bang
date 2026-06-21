package com.jiajiao.jiajiaobang.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Integer id;
    private Integer role;
    private String username;
    private String password;
    private String phone;
    private String email;
    private String avatar;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private Integer status;
}