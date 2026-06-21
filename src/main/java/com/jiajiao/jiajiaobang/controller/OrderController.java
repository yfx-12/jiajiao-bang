package com.jiajiao.jiajiaobang.controller;

import com.jiajiao.jiajiaobang.entity.Demand;
import com.jiajiao.jiajiaobang.entity.OrderInfo;
import com.jiajiao.jiajiaobang.entity.User;
import com.jiajiao.jiajiaobang.mapper.DemandMapper;
import com.jiajiao.jiajiaobang.mapper.OrderInfoMapper;
import com.jiajiao.jiajiaobang.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/my")
    public Map<String, Object> getMyOrders(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        try {
            List<Map<String, Object>> orders;
            if (role == 1) {
                orders = orderInfoMapper.findWithTeacherPhoneByParentId(userId);
            } else if (role == 2) {
                orders = orderInfoMapper.findWithParentPhoneByTeacherId(userId);
            } else {
                result.put("code", 403);
                result.put("message", "无权限");
                return result;
            }
            result.put("code", 200);
            result.put("data", orders);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOrderDetail(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");

        try {
            OrderInfo order = orderInfoMapper.selectById(id);
            if (order == null) {
                result.put("code", 404);
                result.put("message", "订单不存在");
                return result;
            }

            // ★ 权限校验：参与方（家长/教师）或管理员可以查看
            if (!userId.equals(order.getParentId()) && !userId.equals(order.getTeacherId()) && role != 3) {
                result.put("code", 403);
                result.put("message", "无权限查看该订单");
                return result;
            }

            Demand demand = null;
            if (order.getDemandId() != null) {
                demand = demandMapper.selectById(order.getDemandId());
            }

            User parent = userMapper.findById(order.getParentId());
            User teacher = userMapper.findById(order.getTeacherId());

            Map<String, Object> data = new HashMap<>();
            data.put("order", order);
            data.put("demand", demand);
            data.put("parent", parent);
            data.put("teacher", teacher);

            result.put("code", 200);
            result.put("data", data);

        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = orderInfoMapper.updateStatus(id, status);
            if (rows == 0) {
                result.put("code", 400);
                result.put("message", "更新失败：订单不存在或状态无法变更");
                return result;
            }
            result.put("code", 200);
            result.put("message", "状态更新成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/{id}/rate")
    public Map<String, Object> rateOrder(@PathVariable Integer id,
                                         @RequestParam Integer role,
                                         @RequestParam String comment,
                                         @RequestParam Integer rating) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows;
            if (role == 1) {
                rows = orderInfoMapper.rateAsParent(id, comment, rating);
            } else if (role == 2) {
                rows = orderInfoMapper.rateAsTeacher(id, comment, rating);
            } else {
                result.put("code", 403);
                result.put("message", "无权限");
                return result;
            }
            if (rows == 0) {
                result.put("code", 400);
                result.put("message", "评价失败：订单不存在或状态不正确");
                return result;
            }
            result.put("code", 200);
            result.put("message", "评价成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}