package com.jiajiao.jiajiaobang.controller;

import com.jiajiao.jiajiaobang.entity.Demand;
import com.jiajiao.jiajiaobang.entity.Intention;
import com.jiajiao.jiajiaobang.entity.OrderInfo;
import com.jiajiao.jiajiaobang.entity.User;
import com.jiajiao.jiajiaobang.mapper.DemandMapper;
import com.jiajiao.jiajiaobang.mapper.IntentionMapper;
import com.jiajiao.jiajiaobang.mapper.OrderInfoMapper;
import com.jiajiao.jiajiaobang.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/intention")
public class IntentionController {

    @Autowired
    private IntentionMapper intentionMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private UserMapper userMapper;

    @PostMapping
    public Map<String, Object> sendIntention(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            Integer role = (Integer) request.getAttribute("role");

            Integer demandId = (Integer) params.get("demandId");
            String message = (String) params.get("message");

            if (role == 2) {
                // 教师申请需求
                if (demandId == null) {
                    result.put("code", 400);
                    result.put("message", "请选择要申请的需求");
                    return result;
                }
                Demand demand = demandMapper.selectForUpdate(demandId);
                if (demand == null || demand.getStatus() != 1) {
                    result.put("code", 400);
                    result.put("message", "需求不存在或已关闭");
                    return result;
                }
                Intention exist = intentionMapper.checkPending(demandId, userId);
                if (exist != null) {
                    result.put("code", 400);
                    result.put("message", "您已申请过该需求，请等待家长处理");
                    return result;
                }
                Intention intention = new Intention();
                intention.setDemandId(demandId);
                intention.setTeacherId(userId);
                intention.setInitiatorRole("teacher");
                intention.setMessage(message);
                intentionMapper.insert(intention);
            } else if (role == 1) {
                // 家长邀请教师
                Integer teacherId = (Integer) params.get("teacherId");
                if (teacherId == null) {
                    result.put("code", 400);
                    result.put("message", "请选择要邀请的教师");
                    return result;
                }
                String subject = (String) params.get("subject");
                String grade = (String) params.get("grade");
                if (demandId != null) {
                    Demand demand = demandMapper.selectById(demandId);
                    if (demand == null || demand.getStatus() != 1) {
                        result.put("code", 400);
                        result.put("message", "需求不存在或已关闭");
                        return result;
                    }
                }
                Intention intention = new Intention();
                intention.setDemandId(demandId);
                intention.setTeacherId(teacherId);
                intention.setInitiatorRole("parent");
                intention.setMessage(message);
                intention.setSubject(subject);
                intention.setGrade(grade);
                intention.setParentId(userId);  // 保存家长ID
                intentionMapper.insert(intention);
            } else {
                result.put("code", 403);
                result.put("message", "无权限发起意向");
                return result;
            }

            result.put("code", 200);
            result.put("message", "意向发送成功，请等待对方处理");

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("message", "发送失败：" + e.getMessage());
        }
        return result;
    }

    @GetMapping("/received")
    public Map<String, Object> getReceivedIntention(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        try {
            List<Intention> list;
            if (role == 2) {
                list = intentionMapper.findReceivedByTeacherId(userId);
            } else if (role == 1) {
                list = intentionMapper.findReceivedByParentId(userId);
            } else {
                result.put("code", 403);
                result.put("message", "无权限");
                return result;
            }
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/sent")
    public Map<String, Object> getSentIntention(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        try {
            List<Intention> list;
            if (role == 2) {
                list = intentionMapper.findSentByTeacherId(userId);
            } else if (role == 1) {
                list = intentionMapper.findSentByParentId(userId);
            } else {
                result.put("code", 403);
                result.put("message", "无权限");
                return result;
            }
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/unread/count")
    public Map<String, Object> getUnreadCount(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");

        try {
            int count = 0;
            if (role == 2) {
                count = intentionMapper.countUnreadForTeacher(userId);
            } else if (role == 1) {
                count = intentionMapper.countUnreadForParent(userId);
            }
            result.put("code", 200);
            result.put("data", count);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/{id}")
    @Transactional
    public Map<String, Object> handleIntention(@PathVariable Integer id,
                                               @RequestParam String action,
                                               HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");

        try {
            Intention intentionObj = intentionMapper.findById(id);
            if (intentionObj == null) {
                result.put("code", 404);
                result.put("message", "意向不存在");
                return result;
            }
            if (intentionObj.getStatus() != 1) {
                result.put("code", 400);
                result.put("message", "该意向已被处理");
                return result;
            }

            // 权限校验
            if ("teacher".equals(intentionObj.getInitiatorRole())) {
                Demand demand = demandMapper.selectById(intentionObj.getDemandId());
                if (!userId.equals(demand.getParentId())) {
                    result.put("code", 403);
                    result.put("message", "无权限处理该意向");
                    return result;
                }
            } else if ("parent".equals(intentionObj.getInitiatorRole())) {
                if (!userId.equals(intentionObj.getTeacherId())) {
                    result.put("code", 403);
                    result.put("message", "无权限处理该意向");
                    return result;
                }
            } else {
                result.put("code", 400);
                result.put("message", "无效的发起方角色");
                return result;
            }

            if ("accept".equals(action)) {
                OrderInfo order = new OrderInfo();
                order.setTeacherId(intentionObj.getTeacherId());
                order.setStatus(1); // 进行中

                if (intentionObj.getDemandId() != null) {
                    // 有关联需求 → 从 demand 表获取
                    Demand demand = demandMapper.selectForUpdate(intentionObj.getDemandId());
                    if (demand.getStatus() != 1) {
                        result.put("code", 400);
                        result.put("message", "需求已被他人匹配");
                        return result;
                    }
                    order.setDemandId(demand.getId());
                    order.setParentId(demand.getParentId());
                    // ★★★ 关键修复：从 demand 获取科目/年级 ★★★
                    order.setSubject(demand.getSubject());
                    order.setGrade(demand.getGrade());
                    demandMapper.updateStatus(demand.getId(), 2);
                } else {
                    // 无关联需求 → 从 intention 表获取（家长邀请时填写的）
                    if (intentionObj.getParentId() == null) {
                        result.put("code", 400);
                        result.put("message", "缺少家长信息，无法生成订单");
                        return result;
                    }
                    order.setDemandId(null);
                    order.setParentId(intentionObj.getParentId());
                    // ★★★ 关键修复：从 intention 获取科目/年级 ★★★
                    order.setSubject(intentionObj.getSubject());
                    order.setGrade(intentionObj.getGrade());
                }

                orderInfoMapper.insert(order);
                intentionMapper.updateStatus(id, 2);

                result.put("code", 200);
                result.put("message", "已接受，订单已生成！");
                result.put("orderId", order.getId());
            } else if ("reject".equals(action)) {
                intentionMapper.updateStatus(id, 3);
                result.put("code", 200);
                result.put("message", "已拒绝该意向");
            } else {
                result.put("code", 400);
                result.put("message", "无效的操作参数");
            }

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("message", "处理失败：" + e.getMessage());
        }
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getIntentionDetail(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Intention intention = intentionMapper.findById(id);
            if (intention == null) {
                result.put("code", 404);
                result.put("message", "意向不存在");
                return result;
            }
            User teacher = userMapper.findById(intention.getTeacherId());
            Demand demand = null;
            if (intention.getDemandId() != null) {
                demand = demandMapper.selectById(intention.getDemandId());
            }

            Map<String, Object> data = new HashMap<>();
            data.put("intention", intention);
            data.put("teacher", teacher);
            data.put("demand", demand);

            result.put("code", 200);
            result.put("data", data);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}