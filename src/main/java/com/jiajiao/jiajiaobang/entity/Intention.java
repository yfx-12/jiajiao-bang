package com.jiajiao.jiajiaobang.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Intention {
    private Integer id;
    private Integer demandId;
    private Integer teacherId;
    private String initiatorRole;
    private Integer status;
    private String message;
    private LocalDateTime sentAt;
    private LocalDateTime handledAt;
    private String subject;      // 家长邀请时填写的科目
    private String grade;        // 家长邀请时填写的年级
    private Integer parentId;    // 新增：家长直接邀请时记录家长ID
}