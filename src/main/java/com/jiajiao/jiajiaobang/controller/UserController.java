package com.jiajiao.jiajiaobang.controller;

import com.jiajiao.jiajiaobang.entity.User;
import com.jiajiao.jiajiaobang.mapper.UserMapper;
import com.jiajiao.jiajiaobang.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    // 创建 BCrypt 密码编码器（强度 10，兼顾安全与性能）
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    /**
     * 注册接口
     * POST /api/user/register
     */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查手机号是否已存在
            User exist = userMapper.findByPhone(user.getPhone());
            if (exist != null) {
                result.put("code", 400);
                result.put("message", "手机号已注册");
                return result;
            }
            // 密码加密存储
            String encodedPassword = passwordEncoder.encode(user.getPassword());
            user.setPassword(encodedPassword);
            user.setStatus(-1); // 待审核
            userMapper.insert(user);
            result.put("code", 200);
            result.put("message", "注册成功，请等待管理员审核");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "注册失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 登录接口
     * POST /api/user/login
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        String phone = params.get("phone");
        String password = params.get("password");

        User user = userMapper.findByPhone(phone);
        if (user == null) {
            result.put("code", 400);
            result.put("message", "用户不存在");
            return result;
        }
        if (user.getStatus() == 0) {
            result.put("code", 403);
            result.put("message", "账户已被禁用");
            return result;
        }
        if (user.getStatus() == -1) {
            result.put("code", 403);
            result.put("message", "账户正在审核中，请耐心等待");
            return result;
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            result.put("code", 400);
            result.put("message", "密码错误");
            return result;
        }

        // 生成 JWT 令牌
        String token = JwtUtils.generateToken(user.getId(), user.getRole(), user.getPhone());

        // 清除密码，返回安全数据
        user.setPassword(null);

        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("token", token);

        result.put("code", 200);
        result.put("message", "登录成功");
        result.put("data", data);
        return result;
    }

    /**
     * 获取当前登录用户信息（需要认证）
     * GET /api/user/me
     */
    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        User user = userMapper.findById(userId);
        if (user != null) {
            user.setPassword(null);
            result.put("code", 200);
            result.put("data", user);
        } else {
            result.put("code", 404);
            result.put("message", "用户不存在");
        }
        return result;
    }

    /**
     * 根据ID查询用户
     * GET /api/user/{id}
     */
    @GetMapping("/{id}")
    public Map<String, Object> getUserById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        User user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
            result.put("code", 200);
            result.put("data", user);
        } else {
            result.put("code", 404);
            result.put("message", "用户不存在");
        }
        return result;
    }

    /**
     * 更新用户信息（用户名和手机号）
     * PUT /api/user/update
     */
    @PutMapping("/update")
    public Map<String, Object> updateUser(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        String username = params.get("username");
        String phone = params.get("phone");

        try {
            // 校验手机号是否已被其他用户使用
            User exist = userMapper.findByPhone(phone);
            if (exist != null && !exist.getId().equals(userId)) {
                result.put("code", 400);
                result.put("message", "该手机号已被其他用户使用");
                return result;
            }
            int rows = userMapper.updateUsernameAndPhone(userId, username, phone);
            if (rows > 0) {
                result.put("code", 200);
                result.put("message", "更新成功");
            } else {
                result.put("code", 400);
                result.put("message", "更新失败，请稍后重试");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "更新失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 修改密码
     * PUT /api/user/change-password
     * 参数: oldPassword, newPassword
     */
    @PutMapping("/change-password")
    public Map<String, Object> changePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        try {
            User user = userMapper.findById(userId);
            if (user == null) {
                result.put("code", 404);
                result.put("message", "用户不存在");
                return result;
            }
            // 验证旧密码
            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                result.put("code", 400);
                result.put("message", "旧密码错误");
                return result;
            }
            // 加密新密码
            String encodedNewPassword = passwordEncoder.encode(newPassword);
            int rows = userMapper.updatePassword(userId, encodedNewPassword);
            if (rows > 0) {
                result.put("code", 200);
                result.put("message", "密码修改成功");
            } else {
                result.put("code", 400);
                result.put("message", "修改失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "修改失败：" + e.getMessage());
        }
        return result;
    }
}