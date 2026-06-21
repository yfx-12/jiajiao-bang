package com.jiajiao.jiajiaobang.entity;

import lombok.Data;

@Data
public class ParentProfile {
    private Integer id;
    private Integer userId;
    private String realName;
    private Integer gender;
    private String province;
    private String city;
    private String district;
    private String address;
    private String studentGrade;
}