package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.*;
import com.familyschool.mapper.*;
import com.familyschool.security.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Api(tags = "家长功能")
@RestController
@RequestMapping("/parent")
public class ParentController {
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private ParentStudentMapper parentStudentMapper;
    
    @Autowired
    private AttendanceMapper attendanceMapper;
    
    @Autowired
    private ScoreMapper scoreMapper;
    
    @Autowired
    private CourseMapper courseMapper;
    
    @ApiOperation("获取绑定的学生列表")
    @GetMapping("/children")
    public Result<List<SysUser>> getChildren() {
        Long parentId = SecurityUtils.getUserId();
        if (parentId == null) return Result.unauthorized();
        
        LambdaQueryWrapper<ParentStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParentStudent::getParentId, parentId);
        List<ParentStudent> relations = parentStudentMapper.selectList(wrapper);
        
        if (relations.isEmpty()) return Result.success(Collections.emptyList());
        
        Set<Long> studentIds = relations.stream().map(ParentStudent::getStudentId).collect(Collectors.toSet());
        List<SysUser> students = userMapper.selectBatchIds(studentIds);
        students.forEach(s -> s.setPassword(null));
        
        return Result.success(students);
    }
    
    @ApiOperation("获取学生考勤记录")
    @GetMapping("/attendance/{studentId}")
    public Result<PageResult<Attendance>> getChildAttendance(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "50") Long size) {
        Long parentId = SecurityUtils.getUserId();
        if (parentId == null) return Result.unauthorized();
        if (!isMyChild(parentId, studentId)) return Result.error("无权查看该学生信息");
        
        Page<Attendance> page = new Page<>(current, size);
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getStudentId, studentId);
        wrapper.orderByDesc(Attendance::getAttendanceDate);
        
        Page<Attendance> result = attendanceMapper.selectPage(page, wrapper);
        
        List<Attendance> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            Set<Long> courseIds = records.stream().map(Attendance::getCourseId).filter(Objects::nonNull).collect(Collectors.toSet());
            Map<Long, String> courseMap = courseIds.isEmpty() ? Collections.emptyMap() :
                    courseMapper.selectBatchIds(courseIds).stream().collect(Collectors.toMap(Course::getId, Course::getCourseName));
            for (Attendance a : records) {
                if (a.getCourseId() != null) a.setCourseName(courseMap.get(a.getCourseId()));
            }
        }
        
        return Result.success(new PageResult<>(result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords()));
    }
    
    @ApiOperation("获取学生成绩")
    @GetMapping("/scores/{studentId}")
    public Result<PageResult<Score>> getChildScores(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "100") Long size,
            @RequestParam(required = false) String semester) {
        Long parentId = SecurityUtils.getUserId();
        if (parentId == null) return Result.unauthorized();
        if (!isMyChild(parentId, studentId)) return Result.error("无权查看该学生信息");
        
        Page<Score> page = new Page<>(current, size);
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getStudentId, studentId);
        if (semester != null && !semester.isEmpty()) {
            wrapper.eq(Score::getSemester, semester);
        }
        wrapper.orderByDesc(Score::getCreateTime);
        
        Page<Score> result = scoreMapper.selectPage(page, wrapper);
        
        List<Score> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            Set<Long> courseIds = records.stream().map(Score::getCourseId).filter(Objects::nonNull).collect(Collectors.toSet());
            Map<Long, String> courseMap = courseIds.isEmpty() ? Collections.emptyMap() :
                    courseMapper.selectBatchIds(courseIds).stream().collect(Collectors.toMap(Course::getId, Course::getCourseName));
            for (Score s : records) {
                if (s.getCourseId() != null) s.setCourseName(courseMap.get(s.getCourseId()));
            }
        }
        
        return Result.success(new PageResult<>(result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords()));
    }
    
    @ApiOperation("获取学生留级预警信息")
    @GetMapping("/warning/{studentId}")
    public Result<Map<String, Object>> getRetentionWarning(@PathVariable Long studentId) {
        Long parentId = SecurityUtils.getUserId();
        if (parentId == null) return Result.unauthorized();
        if (!isMyChild(parentId, studentId)) return Result.error("无权查看该学生信息");
        
        Map<String, Object> warningData = new HashMap<>();
        
        // 1. 查询所有成绩
        LambdaQueryWrapper<Score> scoreWrapper = new LambdaQueryWrapper<>();
        scoreWrapper.eq(Score::getStudentId, studentId);
        List<Score> allScores = scoreMapper.selectList(scoreWrapper);
        
        // 不及格课程
        List<Score> failedScores = allScores.stream()
                .filter(s -> s.getTotalScore() != null && s.getTotalScore().compareTo(new BigDecimal("60")) < 0)
                .collect(Collectors.toList());
        
        // 填充课程名
        if (!failedScores.isEmpty()) {
            Set<Long> courseIds = failedScores.stream().map(Score::getCourseId).filter(Objects::nonNull).collect(Collectors.toSet());
            Map<Long, String> courseMap = courseIds.isEmpty() ? Collections.emptyMap() :
                    courseMapper.selectBatchIds(courseIds).stream().collect(Collectors.toMap(Course::getId, Course::getCourseName));
            for (Score s : failedScores) {
                if (s.getCourseId() != null) s.setCourseName(courseMap.get(s.getCourseId()));
            }
        }
        
        // 平均绩点
        BigDecimal avgGpa = BigDecimal.ZERO;
        if (!allScores.isEmpty()) {
            BigDecimal totalGpa = allScores.stream()
                    .filter(s -> s.getGpa() != null)
                    .map(Score::getGpa)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            long count = allScores.stream().filter(s -> s.getGpa() != null).count();
            if (count > 0) {
                avgGpa = totalGpa.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP);
            }
        }
        
        // 2. 查询旷课记录
        LambdaQueryWrapper<Attendance> attWrapper = new LambdaQueryWrapper<>();
        attWrapper.eq(Attendance::getStudentId, studentId);
        List<Attendance> allAttendance = attendanceMapper.selectList(attWrapper);
        
        long totalAttendance = allAttendance.size();
        long absentCount = allAttendance.stream().filter(a -> a.getStatus() != null && a.getStatus() == 5).count();
        double absentRate = totalAttendance > 0 ? (double) absentCount / totalAttendance * 100 : 0;
        
        // 3. 判断预警等级
        int warningLevel = 0; // 0-正常 1-黄色预警 2-橙色预警 3-红色预警
        List<String> warningReasons = new ArrayList<>();
        
        if (failedScores.size() >= 5) {
            warningLevel = 3;
            warningReasons.add("不及格科目已达" + failedScores.size() + "门，存在留级风险");
        } else if (failedScores.size() >= 3) {
            warningLevel = 2;
            warningReasons.add("不及格科目" + failedScores.size() + "门，需要重点关注");
        } else if (failedScores.size() >= 1) {
            warningLevel = 1;
            warningReasons.add("有" + failedScores.size() + "门课程不及格");
        }
        
        if (avgGpa.compareTo(new BigDecimal("1.5")) < 0 && !allScores.isEmpty()) {
            warningLevel = Math.max(warningLevel, 2);
            warningReasons.add("平均绩点" + avgGpa + "，低于1.5");
        }
        
        if (absentRate > 30) {
            warningLevel = Math.max(warningLevel, 3);
            warningReasons.add("旷课率" + String.format("%.1f", absentRate) + "%，严重超标");
        } else if (absentRate > 15) {
            warningLevel = Math.max(warningLevel, 2);
            warningReasons.add("旷课率" + String.format("%.1f", absentRate) + "%，偏高");
        }
        
        warningData.put("warningLevel", warningLevel);
        warningData.put("warningReasons", warningReasons);
        warningData.put("failedCount", failedScores.size());
        warningData.put("failedScores", failedScores);
        warningData.put("avgGpa", avgGpa);
        warningData.put("totalCourses", allScores.size());
        warningData.put("absentCount", absentCount);
        warningData.put("totalAttendance", totalAttendance);
        warningData.put("absentRate", Math.round(absentRate * 10) / 10.0);
        
        return Result.success(warningData);
    }
    
    @ApiOperation("获取学生旷课统计")
    @GetMapping("/absent-stats/{studentId}")
    public Result<Map<String, Object>> getAbsentStats(@PathVariable Long studentId) {
        Long parentId = SecurityUtils.getUserId();
        if (parentId == null) return Result.unauthorized();
        if (!isMyChild(parentId, studentId)) return Result.error("无权查看该学生信息");
        
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getStudentId, studentId);
        List<Attendance> allAttendance = attendanceMapper.selectList(wrapper);
        
        long total = allAttendance.size();
        long normalCount = allAttendance.stream().filter(a -> a.getStatus() != null && a.getStatus() == 1).count();
        long lateCount = allAttendance.stream().filter(a -> a.getStatus() != null && a.getStatus() == 2).count();
        long earlyCount = allAttendance.stream().filter(a -> a.getStatus() != null && a.getStatus() == 3).count();
        long leaveCount = allAttendance.stream().filter(a -> a.getStatus() != null && a.getStatus() == 4).count();
        long absentCount = allAttendance.stream().filter(a -> a.getStatus() != null && a.getStatus() == 5).count();
        
        double attendanceRate = total > 0 ? (double) normalCount / total * 100 : 100;
        double absentRate = total > 0 ? (double) absentCount / total * 100 : 0;
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("normalCount", normalCount);
        stats.put("lateCount", lateCount);
        stats.put("earlyCount", earlyCount);
        stats.put("leaveCount", leaveCount);
        stats.put("absentCount", absentCount);
        stats.put("attendanceRate", Math.round(attendanceRate * 10) / 10.0);
        stats.put("absentRate", Math.round(absentRate * 10) / 10.0);
        
        return Result.success(stats);
    }
    
    @ApiOperation("获取学生的辅导员信息")
    @GetMapping("/counselor/{studentId}")
    public Result<SysUser> getCounselor(@PathVariable Long studentId) {
        Long parentId = SecurityUtils.getUserId();
        if (parentId == null) return Result.unauthorized();
        if (!isMyChild(parentId, studentId)) return Result.error("无权查看该学生信息");
        
        SysUser student = userMapper.selectById(studentId);
        if (student == null || student.getClassId() == null) {
            return Result.error("未找到学生班级信息");
        }
        
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getClassId, student.getClassId());
        wrapper.eq(SysUser::getUserType, 5);
        wrapper.eq(SysUser::getDeleted, 0);
        wrapper.last("LIMIT 1");
        SysUser counselor = userMapper.selectOne(wrapper);
        
        if (counselor != null) {
            counselor.setPassword(null);
        }
        return Result.success(counselor);
    }
    
    private boolean isMyChild(Long parentId, Long studentId) {
        LambdaQueryWrapper<ParentStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParentStudent::getParentId, parentId);
        wrapper.eq(ParentStudent::getStudentId, studentId);
        return parentStudentMapper.selectCount(wrapper) > 0;
    }
}
