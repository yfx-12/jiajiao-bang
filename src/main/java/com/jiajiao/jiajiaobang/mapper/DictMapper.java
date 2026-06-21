package com.jiajiao.jiajiaobang.mapper;

import com.jiajiao.jiajiaobang.entity.DictSubject;
import com.jiajiao.jiajiaobang.entity.DictGrade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface DictMapper {

    @Select("SELECT * FROM dict_subject ORDER BY code")
    List<DictSubject> getAllSubjects();

    @Select("SELECT * FROM dict_grade ORDER BY code")
    List<DictGrade> getAllGrades();
}