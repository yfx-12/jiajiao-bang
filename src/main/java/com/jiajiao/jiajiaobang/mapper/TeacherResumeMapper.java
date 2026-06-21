package com.jiajiao.jiajiaobang.mapper;

import com.jiajiao.jiajiaobang.entity.TeacherResume;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TeacherResumeMapper {

    @Select("SELECT * FROM teacher_resume WHERE user_id = #{userId}")
    TeacherResume findByUserId(@Param("userId") Integer userId);

    // ★ 修改：只显示审核通过(1)且公开(is_public=1)且用户正常(status=1)的简历
    @Select("SELECT tr.* FROM teacher_resume tr " +
            "LEFT JOIN user u ON tr.user_id = u.id " +
            "WHERE tr.is_public = 1 AND tr.audit_status = 1 AND u.status = 1 " +
            "ORDER BY tr.created_at DESC")
    List<TeacherResume> findAllPublic();

    // 支持筛选，只显示审核通过的
    @Select("SELECT tr.* FROM teacher_resume tr " +
            "LEFT JOIN user u ON tr.user_id = u.id " +
            "WHERE tr.is_public = 1 AND tr.audit_status = 1 AND u.status = 1 " +
            "AND (#{subject} IS NULL OR tr.subjects LIKE CONCAT('%', #{subject}, '%')) " +
            "AND (#{teachArea} IS NULL OR tr.teach_area LIKE CONCAT('%', #{teachArea}, '%')) " +
            "ORDER BY tr.created_at DESC")
    List<TeacherResume> findAllPublicWithFilter(@Param("subject") String subject, @Param("teachArea") String teachArea);

    // ★ 新增：查询待审核简历（管理员用）
    @Select("SELECT tr.* FROM teacher_resume tr " +
            "LEFT JOIN user u ON tr.user_id = u.id " +
            "WHERE tr.audit_status = 0 " +
            "ORDER BY tr.created_at DESC")
    List<TeacherResume> findPendingAudit();

    // ★ 新增：审核简历（通过/驳回）
    @Update("UPDATE teacher_resume SET audit_status = #{auditStatus}, reject_reason = #{rejectReason} WHERE id = #{id}")
    int updateAuditStatus(@Param("id") Integer id,
                          @Param("auditStatus") Integer auditStatus,
                          @Param("rejectReason") String rejectReason);

    @Insert("INSERT INTO teacher_resume (user_id, real_name, gender, birth_year, education, school, experience, subjects, available_time, hourly_rate, teach_area, certificate, is_public, audit_status) VALUES (#{userId}, #{realName}, #{gender}, #{birthYear}, #{education}, #{school}, #{experience}, #{subjects}, #{availableTime}, #{hourlyRate}, #{teachArea}, #{certificate}, #{isPublic}, 0)")
    int insert(TeacherResume resume);

    @Update("UPDATE teacher_resume SET real_name=#{realName}, gender=#{gender}, birth_year=#{birthYear}, education=#{education}, school=#{school}, experience=#{experience}, subjects=#{subjects}, available_time=#{availableTime}, hourly_rate=#{hourlyRate}, teach_area=#{teachArea}, certificate=#{certificate}, is_public=#{isPublic}, updated_at=NOW() WHERE user_id=#{userId}")
    int update(TeacherResume resume);

    @Update("UPDATE teacher_resume SET is_public = #{isPublic} WHERE id = #{id}")
    int togglePublic(@Param("id") Integer id, @Param("isPublic") Integer isPublic);
}