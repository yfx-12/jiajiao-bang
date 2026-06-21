package com.jiajiao.jiajiaobang.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TeacherResume {
    private Integer id;
    private Integer userId;
    private String realName;
    private Integer gender;
    private Integer birthYear;
    private String education;
    private String school;
    private String experience;
    private String subjects;
    private String availableTime;
    private Double hourlyRate;
    private String teachArea;
    private String certificate;
    private Integer isPublic;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ===== 新增审核字段 =====
    private Integer auditStatus;  // -1驳回, 0待审核, 1已通过
    private String rejectReason;  // 驳回原因
}