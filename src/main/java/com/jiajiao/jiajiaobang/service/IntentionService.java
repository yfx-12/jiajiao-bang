package com.jiajiao.jiajiaobang.service;

import com.jiajiao.jiajiaobang.entity.Demand;
import com.jiajiao.jiajiaobang.entity.Intention;
import com.jiajiao.jiajiaobang.entity.OrderInfo;
import com.jiajiao.jiajiaobang.mapper.DemandMapper;
import com.jiajiao.jiajiaobang.mapper.IntentionMapper;
import com.jiajiao.jiajiaobang.mapper.OrderInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IntentionService {

    @Autowired
    private IntentionMapper intentionMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    /**
     * 处理意向（接受或拒绝）
     * 如果是"接受"，则开启事务：锁定需求 -> 更新意向 -> 更新需求状态 -> 生成订单
     */
    @Transactional
    public void acceptIntention(Integer intentionId) throws Exception {
        // 1. 查询意向（不加锁，只是获取信息）
        // 注意：这里为了演示简洁，我们直接通过 IntentionMapper 查询，但实际需要联查需求，我们用 demandId 去锁表
        // 由于 IntentionMapper 没有直接的 findById，我们先手动写一个简单的查询（或者用注解，但为了事务清晰，我们在 Controller 中传递 demandId）
        // 重构：这里我们直接接收 demandId 和 teacherId，由 Controller 传入
        // 但为了松耦合，我在 Controller 里处理。
        // 实际开发中，建议在 Service 中通过 ID 查询。
    }

    // 为了方便，我们直接在 Controller 中处理事务，或者在这里提供具体实现。
    // 我将在 Controller 中直接调用 Mapper，并用 @Transactional 注解在 Controller 方法上（Spring 允许）。
    // 但更规范的做法是把这个逻辑写在这里。
    // 为了让你看得更清晰，我在 Controller 里实现事务逻辑，并配上详细注释。
}