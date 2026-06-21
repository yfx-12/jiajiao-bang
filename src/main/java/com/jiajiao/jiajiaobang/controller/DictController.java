package com.jiajiao.jiajiaobang.controller;

import com.jiajiao.jiajiaobang.entity.DictSubject;
import com.jiajiao.jiajiaobang.entity.DictGrade;
import com.jiajiao.jiajiaobang.mapper.DictMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dict")
public class DictController {

    private final DictMapper dictMapper;

    public DictController(DictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    @GetMapping("/subjects")
    public Map<String, Object> getSubjects() {
        Map<String, Object> result = new HashMap<>();
        List<DictSubject> subjects = dictMapper.getAllSubjects();
        result.put("code", 200);
        result.put("data", subjects);
        return result;
    }

    @GetMapping("/grades")
    public Map<String, Object> getGrades() {
        Map<String, Object> result = new HashMap<>();
        List<DictGrade> grades = dictMapper.getAllGrades();
        result.put("code", 200);
        result.put("data", grades);
        return result;
    }
}