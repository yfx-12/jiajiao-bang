package com.jiajiao.jiajiaobang.mapper;

import com.jiajiao.jiajiaobang.entity.Intention;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface IntentionMapper {

    @Select("SELECT * FROM intention WHERE teacher_id = #{teacherId} ORDER BY sent_at DESC")
    List<Intention> findByTeacherId(Integer teacherId);

    @Select("SELECT * FROM intention WHERE demand_id IN (SELECT id FROM demand WHERE parent_id = #{parentId}) ORDER BY sent_at DESC")
    List<Intention> findByParentId(Integer parentId);

    @Select("SELECT * FROM intention WHERE demand_id = #{demandId} AND teacher_id = #{teacherId} AND status = 1")
    Intention checkPending(@Param("demandId") Integer demandId, @Param("teacherId") Integer teacherId);

    @Select("SELECT * FROM intention WHERE id = #{id}")
    Intention findById(Integer id);

    @Insert("INSERT INTO intention (demand_id, teacher_id, initiator_role, message, subject, grade, parent_id) VALUES (#{demandId}, #{teacherId}, #{initiatorRole}, #{message}, #{subject}, #{grade}, #{parentId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Intention intention);

    @Update("UPDATE intention SET status = #{status}, handled_at = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    // 直接 SELECT *，让 MyBatis 自动映射所有字段
    @Select("SELECT * FROM intention WHERE teacher_id = #{teacherId} AND initiator_role = 'parent' ORDER BY sent_at DESC")
    List<Intention> findReceivedByTeacherId(Integer teacherId);

    @Select("SELECT i.* FROM intention i JOIN demand d ON i.demand_id = d.id WHERE d.parent_id = #{parentId} AND i.initiator_role = 'teacher' ORDER BY i.sent_at DESC")
    List<Intention> findReceivedByParentId(@Param("parentId") Integer parentId);

    @Select("SELECT * FROM intention WHERE teacher_id = #{teacherId} AND initiator_role = 'teacher' ORDER BY sent_at DESC")
    List<Intention> findSentByTeacherId(Integer teacherId);

    @Select("SELECT i.* FROM intention i LEFT JOIN demand d ON i.demand_id = d.id WHERE (d.parent_id = #{parentId} OR i.parent_id = #{parentId}) AND i.initiator_role = 'parent' ORDER BY i.sent_at DESC")
    List<Intention> findSentByParentId(@Param("parentId") Integer parentId);

    @Select("SELECT COUNT(*) FROM intention WHERE teacher_id = #{userId} AND status = 1 AND initiator_role = 'parent'")
    Integer countUnreadForTeacher(@Param("userId") Integer userId);

    @Select("SELECT COUNT(*) FROM intention i JOIN demand d ON i.demand_id = d.id WHERE d.parent_id = #{userId} AND i.status = 1 AND i.initiator_role = 'teacher'")
    Integer countUnreadForParent(@Param("userId") Integer userId);
}