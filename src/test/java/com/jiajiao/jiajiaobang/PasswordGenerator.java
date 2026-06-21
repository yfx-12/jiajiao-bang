package com.jiajiao.jiajiaobang;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
        String encoded = encoder.encode("123456");
        System.out.println("生成的加密密码：");
        System.out.println(encoded);
    }
}