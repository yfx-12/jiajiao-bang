package com.jiajiao.jiajiaobang.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OrderInfo {
    private Integer id;
    private Integer demandId;
    private Integer teacherId;
    private Integer parentId;
    private LocalDateTime confirmedAt;
    private Integer status;
    private LocalDateTime completedAt;
    private String parentComment;
    private String teacherComment;
    private Integer parentRating;
    private Integer teacherRating;

    // ===== 新增字段 =====
    private String subject;
    private String grade;
}