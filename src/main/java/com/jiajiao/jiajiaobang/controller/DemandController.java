package com.jiajiao.jiajiaobang.controller;

import com.jiajiao.jiajiaobang.entity.Demand;
import com.jiajiao.jiajiaobang.mapper.DemandMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/demand")
public class DemandController {

    @Autowired
    private DemandMapper demandMapper;

    @PostMapping
    public Map<String, Object> createDemand(@RequestBody Demand demand, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            demand.setParentId(userId);
            demand.setStatus(1);
            demandMapper.insert(demand);
            result.put("code", 200);
            result.put("message", "需求发布成功");
            result.put("data", demand);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "发布失败：" + e.getMessage());
        }
        return result;
    }

    @GetMapping("/my")
    public Map<String, Object> getMyDemands(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        List<Demand> demands = demandMapper.findByParentId(userId);
        result.put("code", 200);
        result.put("data", demands);
        return result;
    }

    @GetMapping("/open")
    public Map<String, Object> getOpenDemands(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String location) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Demand> demands = demandMapper.findOpenDemandsWithFilter(subject, location);
            result.put("code", 200);
            result.put("data", demands);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/close/{id}")
    public Map<String, Object> closeDemand(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            List<Demand> myDemands = demandMapper.findByParentId(userId);
            boolean hasPermission = myDemands.stream().anyMatch(d -> d.getId().equals(id));
            if (!hasPermission) {
                result.put("code", 403);
                result.put("message", "无权限操作此需求");
                return result;
            }
            demandMapper.updateStatus(id, 3);
            result.put("code", 200);
            result.put("message", "下架成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "操作失败：" + e.getMessage());
        }
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getDemandById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        Demand demand = demandMapper.selectById(id);
        if (demand != null) {
            result.put("code", 200);
            result.put("data", demand);
        } else {
            result.put("code", 404);
            result.put("message", "需求不存在");
        }
        return result;
    }
}