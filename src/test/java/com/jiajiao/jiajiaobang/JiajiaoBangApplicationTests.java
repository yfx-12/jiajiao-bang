package com.jiajiao.jiajiaobang;

import com.jiajiao.jiajiaobang.mapper.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class JiajiaoBangApplicationTests {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ParentProfileMapper parentProfileMapper;
    @Autowired
    private TeacherResumeMapper teacherResumeMapper;
    @Autowired
    private DemandMapper demandMapper;
    @Autowired
    private IntentionMapper intentionMapper;
    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Test
    void testAllMappers() {
        System.out.println("✅ 所有 Mapper 已成功注入！");
        System.out.println("UserMapper: " + userMapper.getClass().getName());
        System.out.println("ParentProfileMapper: " + parentProfileMapper.getClass().getName());
        System.out.println("TeacherResumeMapper: " + teacherResumeMapper.getClass().getName());
        System.out.println("DemandMapper: " + demandMapper.getClass().getName());
        System.out.println("IntentionMapper: " + intentionMapper.getClass().getName());
        System.out.println("OrderInfoMapper: " + orderInfoMapper.getClass().getName());

        // 测试数据库查询
        System.out.println("尝试查询用户表: " + userMapper.findByPhone("13800000000"));
        System.out.println("🎉 数据库连接和 Mapper 全部正常！");
    }
}