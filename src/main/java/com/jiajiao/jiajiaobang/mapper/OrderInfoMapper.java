package com.jiajiao.jiajiaobang.mapper;

import com.jiajiao.jiajiaobang.entity.OrderInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderInfoMapper {

    @Insert("INSERT INTO order_info (demand_id, teacher_id, parent_id, status, subject, grade) VALUES (#{demandId}, #{teacherId}, #{parentId}, #{status}, #{subject}, #{grade})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderInfo order);

    @Update("UPDATE order_info SET status = #{status}, completed_at = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Update("UPDATE order_info SET parent_comment = #{comment}, parent_rating = #{rating} WHERE id = #{id}")
    int rateAsParent(@Param("id") Integer id, @Param("comment") String comment, @Param("rating") Integer rating);

    @Update("UPDATE order_info SET teacher_comment = #{comment}, teacher_rating = #{rating} WHERE id = #{id}")
    int rateAsTeacher(@Param("id") Integer id, @Param("comment") String comment, @Param("rating") Integer rating);

    @Select("SELECT COUNT(*) FROM order_info")
    int countAll();

    // 家长查看订单
    @Select("SELECT o.*, u.phone AS teacherPhone, u.username AS teacherName " +
            "FROM order_info o " +
            "LEFT JOIN user u ON o.teacher_id = u.id " +
            "WHERE o.parent_id = #{parentId} " +
            "ORDER BY o.confirmed_at DESC")
    List<Map<String, Object>> findWithTeacherPhoneByParentId(Integer parentId);

    // 教师查看订单
    @Select("SELECT o.*, u.phone AS parentPhone, u.username AS parentName " +
            "FROM order_info o " +
            "LEFT JOIN user u ON o.parent_id = u.id " +
            "WHERE o.teacher_id = #{teacherId} " +
            "ORDER BY o.confirmed_at DESC")
    List<Map<String, Object>> findWithParentPhoneByTeacherId(Integer teacherId);

    // ===== 评价相关 =====
    @Select("SELECT IFNULL(ROUND(AVG(parent_rating), 1), 0) FROM order_info WHERE teacher_id = #{teacherId} AND parent_rating IS NOT NULL AND status = 2")
    Double getAverageRatingByTeacherId(Integer teacherId);

    @Select("SELECT COUNT(*) FROM order_info WHERE teacher_id = #{teacherId} AND parent_rating IS NOT NULL AND status = 2")
    Integer getRatingCountByTeacherId(Integer teacherId);

    // 确认查询的是 parent_comment（家长对教师的评价）
    @Select("SELECT o.parent_rating AS rating, o.parent_comment AS comment, o.completed_at, " +
            "u.username AS reviewerName " +
            "FROM order_info o " +
            "LEFT JOIN user u ON o.parent_id = u.id " +
            "WHERE o.teacher_id = #{teacherId} AND o.parent_comment IS NOT NULL AND o.status = 2 " +
            "ORDER BY o.completed_at DESC")
    List<Map<String, Object>> getRatingsByTeacherId(Integer teacherId);

    @Select("SELECT * FROM order_info WHERE id = #{id}")
    OrderInfo selectById(Integer id);

    // ===== 新增：管理员查询所有订单 =====
    @Select("SELECT o.*, " +
            "p.username AS parentName, p.phone AS parentPhone, " +
            "t.username AS teacherName, t.phone AS teacherPhone, " +
            "d.subject AS subject, d.grade AS grade " +
            "FROM order_info o " +
            "LEFT JOIN user p ON o.parent_id = p.id " +
            "LEFT JOIN user t ON o.teacher_id = t.id " +
            "LEFT JOIN demand d ON o.demand_id = d.id " +
            "WHERE (#{status} IS NULL OR o.status = #{status}) " +
            "ORDER BY o.confirmed_at DESC")
    List<Map<String, Object>> findAllOrders(@Param("status") Integer status);
}