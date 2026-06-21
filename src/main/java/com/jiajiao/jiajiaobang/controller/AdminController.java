package com.jiajiao.jiajiaobang.controller;

import com.jiajiao.jiajiaobang.entity.Demand;
import com.jiajiao.jiajiaobang.entity.User;
import com.jiajiao.jiajiaobang.mapper.DemandMapper;
import com.jiajiao.jiajiaobang.mapper.OrderInfoMapper;
import com.jiajiao.jiajiaobang.mapper.UserMapper;
import com.jiajiao.jiajiaobang.mapper.TeacherResumeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private TeacherResumeMapper teacherResumeMapper;

    // ===== 原有统计接口 =====
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("userCount", userMapper.countAll());
            stats.put("pendingUserCount", userMapper.countByStatus(-1));
            stats.put("demandCount", demandMapper.countAll());
            stats.put("orderCount", orderInfoMapper.countAll());
            result.put("code", 200);
            result.put("data", stats);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // ===== 用户管理 =====
    @GetMapping("/users")
    public Map<String, Object> listUsers() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<User> users = userMapper.findAll();
            users.forEach(u -> u.setPassword(null));
            result.put("code", 200);
            result.put("data", users);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/user/{id}/approve")
    public Map<String, Object> approveUser(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            userMapper.updateStatus(id, 1);
            result.put("code", 200);
            result.put("message", "用户审核通过");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/user/{id}/ban")
    public Map<String, Object> banUser(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            userMapper.updateStatus(id, 0);
            result.put("code", 200);
            result.put("message", "用户已禁用");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // ===== 需求管理 =====
    @GetMapping("/demands")
    public Map<String, Object> listDemands() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Demand> demands = demandMapper.findAll();
            result.put("code", 200);
            result.put("data", demands);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/demand/{id}")
    public Map<String, Object> deleteDemand(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            demandMapper.deleteById(id);
            result.put("code", 200);
            result.put("message", "需求已删除");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // ===== ★ 新增：订单管理 =====
    @GetMapping("/orders")
    public Map<String, Object> listOrders(@RequestParam(required = false) Integer status) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> orders = orderInfoMapper.findAllOrders(status);
            result.put("code", 200);
            result.put("data", orders);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/order/{id}/cancel")
    public Map<String, Object> cancelOrder(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            orderInfoMapper.updateStatus(id, 3);
            result.put("code", 200);
            result.put("message", "订单已取消");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}