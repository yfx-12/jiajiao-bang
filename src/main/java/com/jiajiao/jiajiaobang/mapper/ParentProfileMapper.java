package com.jiajiao.jiajiaobang.mapper;

import com.jiajiao.jiajiaobang.entity.ParentProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;

@Mapper
public interface ParentProfileMapper {

    @Select("SELECT * FROM parent_profile WHERE user_id = #{userId}")
    ParentProfile findByUserId(@Param("userId") Integer userId);

    @Insert("INSERT INTO parent_profile (user_id, real_name, gender, province, city, district, address, student_grade) VALUES (#{userId}, #{realName}, #{gender}, #{province}, #{city}, #{district}, #{address}, #{studentGrade})")
    int insert(ParentProfile profile);
}