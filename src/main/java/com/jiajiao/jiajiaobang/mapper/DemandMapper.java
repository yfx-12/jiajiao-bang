package com.jiajiao.jiajiaobang.mapper;

import com.jiajiao.jiajiaobang.entity.Demand;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DemandMapper {

    @Select("SELECT * FROM demand WHERE parent_id = #{parentId}")
    List<Demand> findByParentId(@Param("parentId") Integer parentId);

    @Select("SELECT * FROM demand WHERE status = 1 ORDER BY created_at DESC")
    List<Demand> findOpenDemands();

    @Select("SELECT * FROM demand WHERE status = 1 " +
            "AND (#{subject} IS NULL OR subject LIKE CONCAT('%', #{subject}, '%')) " +
            "AND (#{location} IS NULL OR location LIKE CONCAT('%', #{location}, '%')) " +
            "ORDER BY created_at DESC")
    List<Demand> findOpenDemandsWithFilter(@Param("subject") String subject, @Param("location") String location);

    @Insert("INSERT INTO demand (parent_id, subject, grade, teach_mode, expected_salary, location, time_require, description) VALUES (#{parentId}, #{subject}, #{grade}, #{teachMode}, #{expectedSalary}, #{location}, #{timeRequire}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Demand demand);

    @Update("UPDATE demand SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    /**
     * 带行锁查询需求（用于并发控制）
     */
    @Select("SELECT * FROM demand WHERE id = #{id} FOR UPDATE")
    Demand selectForUpdate(Integer id);

    @Select("SELECT * FROM demand WHERE id = #{id}")
    Demand selectById(Integer id);

    @Select("SELECT * FROM demand")
    List<Demand> findAll();

    @Delete("DELETE FROM demand WHERE id = #{id}")
    int deleteById(Integer id);

    @Select("SELECT COUNT(*) FROM demand")
    int countAll();
}