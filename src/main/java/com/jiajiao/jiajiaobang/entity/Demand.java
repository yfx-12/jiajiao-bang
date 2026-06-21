package com.jiajiao.jiajiaobang.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Demand {
    private Integer id;
    private Integer parentId;
    private String subject;
    private String grade;
    private Integer teachMode;
    private String expectedSalary;
    private String location;
    private String timeRequire;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer status;
}