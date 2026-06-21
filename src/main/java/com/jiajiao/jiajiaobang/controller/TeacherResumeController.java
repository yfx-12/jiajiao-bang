package com.jiajiao.jiajiaobang.controller;

import com.jiajiao.jiajiaobang.entity.TeacherResume;
import com.jiajiao.jiajiaobang.mapper.OrderInfoMapper;
import com.jiajiao.jiajiaobang.mapper.TeacherResumeMapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
public class TeacherResumeController {

    private final TeacherResumeMapper teacherResumeMapper;
    private final OrderInfoMapper orderInfoMapper;

    public TeacherResumeController(TeacherResumeMapper teacherResumeMapper, OrderInfoMapper orderInfoMapper) {
        this.teacherResumeMapper = teacherResumeMapper;
        this.orderInfoMapper = orderInfoMapper;
    }

    @PostMapping
    public Map<String, Object> saveResume(@RequestBody TeacherResume resume, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            resume.setUserId(userId);
            TeacherResume existing = teacherResumeMapper.findByUserId(userId);
            if (existing == null) {
                resume.setIsPublic(1);
                teacherResumeMapper.insert(resume);
                result.put("message", "简历创建成功");
            } else {
                resume.setId(existing.getId());
                teacherResumeMapper.update(resume);
                result.put("message", "简历更新成功");
            }
            result.put("code", 200);
            result.put("data", resume);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "保存失败：" + e.getMessage());
        }
        return result;
    }

    @GetMapping("/my")
    public Map<String, Object> getMyResume(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        TeacherResume resume = teacherResumeMapper.findByUserId(userId);
        result.put("code", 200);
        result.put("data", resume);
        return result;
    }

    /**
     * 获取所有公开简历（支持筛选）
     */
    @GetMapping("/all")
    public Map<String, Object> getAllPublicResumes(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String teachArea) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<TeacherResume> resumes = teacherResumeMapper.findAllPublicWithFilter(subject, teachArea);
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (TeacherResume resume : resumes) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", resume.getId());
                item.put("userId", resume.getUserId());
                item.put("realName", resume.getRealName());
                item.put("gender", resume.getGender());
                item.put("birthYear", resume.getBirthYear());
                item.put("education", resume.getEducation());
                item.put("school", resume.getSchool());
                item.put("experience", resume.getExperience());
                item.put("subjects", resume.getSubjects());
                item.put("availableTime", resume.getAvailableTime());
                item.put("hourlyRate", resume.getHourlyRate());
                item.put("teachArea", resume.getTeachArea());
                item.put("certificate", resume.getCertificate());
                item.put("isPublic", resume.getIsPublic());
                item.put("createdAt", resume.getCreatedAt());
                item.put("updatedAt", resume.getUpdatedAt());

                Double avgRating = orderInfoMapper.getAverageRatingByTeacherId(resume.getUserId());
                Integer ratingCount = orderInfoMapper.getRatingCountByTeacherId(resume.getUserId());
                item.put("avgRating", avgRating != null ? Math.round(avgRating * 10) / 10.0 : 0);
                item.put("ratingCount", ratingCount != null ? ratingCount : 0);

                resultList.add(item);
            }
            result.put("code", 200);
            result.put("data", resultList);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/toggle/{id}")
    public Map<String, Object> toggleResume(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            TeacherResume resume = teacherResumeMapper.findByUserId(userId);
            if (resume == null) {
                result.put("code", 404);
                result.put("message", "简历不存在");
                return result;
            }
            int newStatus = resume.getIsPublic() == 1 ? 0 : 1;
            teacherResumeMapper.togglePublic(id, newStatus);
            result.put("code", 200);
            result.put("message", newStatus == 1 ? "简历已上架" : "简历已下架");
            result.put("isPublic", newStatus);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/ratings/{teacherId}")
    public Map<String, Object> getTeacherRatings(@PathVariable Integer teacherId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> data = new HashMap<>();
            Double avgRating = orderInfoMapper.getAverageRatingByTeacherId(teacherId);
            Integer ratingCount = orderInfoMapper.getRatingCountByTeacherId(teacherId);
            List<Map<String, Object>> ratings = orderInfoMapper.getRatingsByTeacherId(teacherId);

            data.put("avgRating", avgRating != null ? Math.round(avgRating * 10) / 10.0 : 0);
            data.put("ratingCount", ratingCount != null ? ratingCount : 0);
            data.put("ratings", ratings != null ? ratings : new ArrayList<>());

            result.put("code", 200);
            result.put("data", data);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // ===== 新增：管理员获取待审核简历列表 =====
    @GetMapping("/pending")
    public Map<String, Object> getPendingResumes(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer role = (Integer) request.getAttribute("role");
        if (role != 3) {
            result.put("code", 403);
            result.put("message", "无权限");
            return result;
        }
        try {
            List<TeacherResume> resumes = teacherResumeMapper.findPendingAudit();
            result.put("code", 200);
            result.put("data", resumes);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // ===== 新增：管理员审核简历 =====
    @PutMapping("/audit/{id}")
    public Map<String, Object> auditResume(@PathVariable Integer id,
                                           @RequestParam Integer status, // -1驳回, 1通过
                                           @RequestParam(required = false) String reason,
                                           HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer role = (Integer) request.getAttribute("role");
        if (role != 3) {
            result.put("code", 403);
            result.put("message", "无权限");
            return result;
        }
        try {
            teacherResumeMapper.updateAuditStatus(id, status, reason);
            String msg = status == 1 ? "审核通过" : "已驳回" + (reason != null ? "，原因：" + reason : "");
            result.put("code", 200);
            result.put("message", msg);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}