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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 教务管理Controller
 */
@Api(tags = "教务管理")
@RestController
@RequestMapping("/education")
public class EducationController {
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private CourseScheduleMapper scheduleMapper;
    
    @Autowired
    private ScoreMapper scoreMapper;
    
    @Autowired
    private AttendanceMapper attendanceMapper;
    
    @Autowired
    private CourseSelectionMapper courseSelectionMapper;
    
    @Autowired
    private OrgCollegeMapper collegeMapper;
    
    @Autowired
    private OrgClassMapper classMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    // ========== 课程管理 ==========
    
    @ApiOperation("分页查询课程")
    @GetMapping("/course/page")
    public Result<PageResult<Course>> pageCourse(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Course query) {
        Page<Course> page = new Page<>(current, size);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getCourseName()), Course::getCourseName, query.getCourseName());
            wrapper.eq(query.getCourseType() != null, Course::getCourseType, query.getCourseType());
            wrapper.eq(query.getCollegeId() != null, Course::getCollegeId, query.getCollegeId());
        }
        wrapper.eq(Course::getDeleted, 0);
        wrapper.orderByAsc(Course::getCourseCode);
        
        Page<Course> result = courseMapper.selectPage(page, wrapper);
        
        // 填充学院名称
        List<Course> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            Set<Long> collegeIds = records.stream()
                    .map(Course::getCollegeId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());
            Map<Long, String> collegeMap = collegeIds.isEmpty() ? Collections.emptyMap() :
                    collegeMapper.selectBatchIds(collegeIds).stream()
                            .collect(Collectors.toMap(OrgCollege::getId, OrgCollege::getCollegeName));
            for (Course course : records) {
                if (course.getCollegeId() != null) {
                    course.setCollegeName(collegeMap.get(course.getCollegeId()));
                }
            }
        }
        
        PageResult<Course> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取课程列表")
    @GetMapping("/course/list")
    public Result<List<Course>> listCourse(@RequestParam(required = false) Long collegeId) {
        Long userId = SecurityUtils.getUserId();
        SysUser currentUser = userId != null ? userMapper.selectById(userId) : null;
        
        // 如果是教师，只返回自己教的课程
        if (currentUser != null && currentUser.getUserType() != null && currentUser.getUserType() == 6) {
            // 查询教师的课程安排，获取课程ID
            LambdaQueryWrapper<CourseSchedule> scheduleWrapper = new LambdaQueryWrapper<>();
            scheduleWrapper.eq(CourseSchedule::getTeacherId, userId);
            List<CourseSchedule> schedules = scheduleMapper.selectList(scheduleWrapper);
            
            if (schedules.isEmpty()) {
                return Result.success(Collections.emptyList());
            }
            
            Set<Long> courseIds = schedules.stream().map(CourseSchedule::getCourseId).collect(Collectors.toSet());
            List<Course> courses = courseMapper.selectBatchIds(courseIds);
            return Result.success(courses);
        }
        
        // 其他用户返回所有课程
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(collegeId != null, Course::getCollegeId, collegeId);
        wrapper.eq(Course::getDeleted, 0);
        wrapper.eq(Course::getStatus, 1);
        return Result.success(courseMapper.selectList(wrapper));
    }
    
    @ApiOperation("新增课程")
    @PostMapping("/course")
    public Result<Boolean> addCourse(@RequestBody Course course) {
        course.setDeleted(0);
        course.setStatus(1);
        return Result.success(courseMapper.insert(course) > 0);
    }
    
    @ApiOperation("修改课程")
    @PutMapping("/course")
    public Result<Boolean> updateCourse(@RequestBody Course course) {
        return Result.success(courseMapper.updateById(course) > 0);
    }
    
    @ApiOperation("删除课程")
    @DeleteMapping("/course/{id}")
    public Result<Boolean> deleteCourse(@PathVariable Long id) {
        Course course = new Course();
        course.setId(id);
        course.setDeleted(1);
        return Result.success(courseMapper.updateById(course) > 0);
    }
    
    // ========== 课表管理 ==========
    
    @ApiOperation("分页查询课表")
    @GetMapping("/schedule/page")
    public Result<PageResult<CourseSchedule>> pageSchedule(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            CourseSchedule query) {
        Page<CourseSchedule> page = new Page<>(current, size);
        LambdaQueryWrapper<CourseSchedule> wrapper = new LambdaQueryWrapper<>();
        
        // 如果没有传 classId，自动获取当前用户的班级
        Long classId = query != null ? query.getClassId() : null;
        if (classId == null) {
            Long userId = SecurityUtils.getUserId();
            if (userId != null) {
                SysUser currentUser = userMapper.selectById(userId);
                if (currentUser != null && currentUser.getClassId() != null) {
                    classId = currentUser.getClassId();
                }
            }
        }
        
        if (query != null) {
            wrapper.eq(StringUtils.isNotBlank(query.getSemester()), CourseSchedule::getSemester, query.getSemester());
            wrapper.eq(classId != null, CourseSchedule::getClassId, classId);
            wrapper.eq(query.getCourseId() != null, CourseSchedule::getCourseId, query.getCourseId());
            wrapper.eq(query.getTeacherId() != null, CourseSchedule::getTeacherId, query.getTeacherId());
        } else if (classId != null) {
            wrapper.eq(CourseSchedule::getClassId, classId);
        }
        wrapper.orderByAsc(CourseSchedule::getWeekDay).orderByAsc(CourseSchedule::getStartSection);
        
        Page<CourseSchedule> result = scheduleMapper.selectPage(page, wrapper);
        
        // 填充课程名称、班级名称、教师姓名
        List<CourseSchedule> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            Set<Long> courseIds = records.stream().map(CourseSchedule::getCourseId).filter(id -> id != null).collect(Collectors.toSet());
            Set<Long> classIds = records.stream().map(CourseSchedule::getClassId).filter(id -> id != null).collect(Collectors.toSet());
            Set<Long> teacherIds = records.stream().map(CourseSchedule::getTeacherId).filter(id -> id != null).collect(Collectors.toSet());
            
            Map<Long, String> courseMap = courseIds.isEmpty() ? Collections.emptyMap() :
                    courseMapper.selectBatchIds(courseIds).stream().collect(Collectors.toMap(Course::getId, Course::getCourseName));
            Map<Long, String> classMap = classIds.isEmpty() ? Collections.emptyMap() :
                    classMapper.selectBatchIds(classIds).stream().collect(Collectors.toMap(OrgClass::getId, OrgClass::getClassName));
            Map<Long, String> teacherMap = teacherIds.isEmpty() ? Collections.emptyMap() :
                    userMapper.selectBatchIds(teacherIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
            
            for (CourseSchedule schedule : records) {
                if (schedule.getCourseId() != null) schedule.setCourseName(courseMap.get(schedule.getCourseId()));
                if (schedule.getClassId() != null) schedule.setClassName(classMap.get(schedule.getClassId()));
                if (schedule.getTeacherId() != null) schedule.setTeacherName(teacherMap.get(schedule.getTeacherId()));
            }
        }
        
        PageResult<CourseSchedule> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("新增课表")
    @PostMapping("/schedule")
    public Result<Boolean> addSchedule(@RequestBody CourseSchedule schedule) {
        return Result.success(scheduleMapper.insert(schedule) > 0);
    }
    
    @ApiOperation("修改课表")
    @PutMapping("/schedule")
    public Result<Boolean> updateSchedule(@RequestBody CourseSchedule schedule) {
        return Result.success(scheduleMapper.updateById(schedule) > 0);
    }
    
    @ApiOperation("删除课表")
    @DeleteMapping("/schedule/{id}")
    public Result<Boolean> deleteSchedule(@PathVariable Long id) {
        return Result.success(scheduleMapper.deleteById(id) > 0);
    }
    
    // ========== 成绩管理 ==========
    
    @ApiOperation("分页查询成绩")
    @GetMapping("/score/page")
    public Result<PageResult<Score>> pageScore(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Score query) {
        Long userId = SecurityUtils.getUserId();
        SysUser currentUser = userId != null ? userMapper.selectById(userId) : null;
        
        Page<Score> page = new Page<>(current, size);
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        
        // 教师只能看到自己教的课程的成绩
        if (currentUser != null && currentUser.getUserType() != null && currentUser.getUserType() == 6) {
            LambdaQueryWrapper<CourseSchedule> scheduleWrapper = new LambdaQueryWrapper<>();
            scheduleWrapper.eq(CourseSchedule::getTeacherId, userId);
            List<CourseSchedule> schedules = scheduleMapper.selectList(scheduleWrapper);
            
            if (schedules.isEmpty()) {
                return Result.success(new PageResult<>(0L, 0L, current, size, Collections.emptyList()));
            }
            
            Set<Long> courseIds = schedules.stream().map(CourseSchedule::getCourseId).collect(Collectors.toSet());
            wrapper.in(Score::getCourseId, courseIds);
        }
        
        if (query != null) {
            wrapper.eq(StringUtils.isNotBlank(query.getSemester()), Score::getSemester, query.getSemester());
            wrapper.eq(query.getStudentId() != null, Score::getStudentId, query.getStudentId());
            wrapper.eq(query.getCourseId() != null, Score::getCourseId, query.getCourseId());
        }
        wrapper.orderByDesc(Score::getCreateTime);
        
        Page<Score> result = scoreMapper.selectPage(page, wrapper);
        
        // 填充学生信息和课程信息
        List<Score> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            Set<Long> studentIds = records.stream().map(Score::getStudentId).filter(id -> id != null).collect(Collectors.toSet());
            Set<Long> courseIds = records.stream().map(Score::getCourseId).filter(id -> id != null).collect(Collectors.toSet());
            
            Map<Long, SysUser> studentMap = studentIds.isEmpty() ? Collections.emptyMap() :
                    userMapper.selectBatchIds(studentIds).stream().collect(Collectors.toMap(SysUser::getId, u -> u));
            Map<Long, String> courseMap = courseIds.isEmpty() ? Collections.emptyMap() :
                    courseMapper.selectBatchIds(courseIds).stream().collect(Collectors.toMap(Course::getId, Course::getCourseName));
            
            for (Score score : records) {
                if (score.getStudentId() != null) {
                    SysUser student = studentMap.get(score.getStudentId());
                    if (student != null) {
                        score.setStudentNo(student.getUsername());
                        score.setStudentName(student.getRealName());
                    }
                }
                if (score.getCourseId() != null) {
                    score.setCourseName(courseMap.get(score.getCourseId()));
                }
            }
        }
        
        PageResult<Score> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("录入成绩")
    @PostMapping("/score")
    public Result<Boolean> addScore(@RequestBody Score score) {
        // 计算总成绩和绩点
        calculateScore(score);
        return Result.success(scoreMapper.insert(score) > 0);
    }
    
    @ApiOperation("修改成绩")
    @PutMapping("/score")
    public Result<Boolean> updateScore(@RequestBody Score score) {
        // 重新计算总成绩和绩点
        calculateScore(score);
        return Result.success(scoreMapper.updateById(score) > 0);
    }
    
    @ApiOperation("删除成绩")
    @DeleteMapping("/score/{id}")
    public Result<Boolean> deleteScore(@PathVariable Long id) {
        return Result.success(scoreMapper.deleteById(id) > 0);
    }
    
    /**
     * 计算总成绩和绩点
     */
    private void calculateScore(Score score) {
        // 计算总成绩：平时30% + 期中20% + 期末50%
        BigDecimal total = BigDecimal.ZERO;
        if (score.getRegularScore() != null) {
            total = total.add(score.getRegularScore().multiply(new BigDecimal("0.3")));
        }
        if (score.getMidtermScore() != null) {
            total = total.add(score.getMidtermScore().multiply(new BigDecimal("0.2")));
        }
        if (score.getFinalScore() != null) {
            total = total.add(score.getFinalScore().multiply(new BigDecimal("0.5")));
        }
        score.setTotalScore(total);
        
        // 计算绩点
        double totalValue = total.doubleValue();
        BigDecimal gpa;
        if (totalValue >= 90) {
            gpa = new BigDecimal("4.0");
        } else if (totalValue >= 85) {
            gpa = new BigDecimal("3.7");
        } else if (totalValue >= 82) {
            gpa = new BigDecimal("3.3");
        } else if (totalValue >= 78) {
            gpa = new BigDecimal("3.0");
        } else if (totalValue >= 75) {
            gpa = new BigDecimal("2.7");
        } else if (totalValue >= 72) {
            gpa = new BigDecimal("2.3");
        } else if (totalValue >= 68) {
            gpa = new BigDecimal("2.0");
        } else if (totalValue >= 64) {
            gpa = new BigDecimal("1.5");
        } else if (totalValue >= 60) {
            gpa = new BigDecimal("1.0");
        } else {
            gpa = new BigDecimal("0.0");
        }
        score.setGpa(gpa);
    }
    
    // ========== 选课管理 ==========
    
    @ApiOperation("学生选课")
    @PostMapping("/course/select")
    public Result<Boolean> selectCourse(@RequestBody CourseSelection selection) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) return Result.unauthorized();
        selection.setStudentId(userId);
        if (selection.getStatus() == null) {
            selection.setStatus(1);
        }
        if (selection.getCreateTime() == null) {
            selection.setCreateTime(java.time.LocalDateTime.now());
        }
        
        // 查询是否已选过
        LambdaQueryWrapper<CourseSelection> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(CourseSelection::getStudentId, userId);
        checkWrapper.eq(CourseSelection::getCourseId, selection.getCourseId());
        checkWrapper.eq(CourseSelection::getSemester, selection.getSemester());
        CourseSelection existing = courseSelectionMapper.selectOne(checkWrapper);
        
        if (existing != null) {
            if (existing.getStatus() == 1) {
                return Result.error("您已选过该课程");
            }
            // 曾退选过，重新选课
            existing.setStatus(1);
            existing.setCreateTime(java.time.LocalDateTime.now());
            return Result.success(courseSelectionMapper.updateById(existing) > 0);
        }
        
        return Result.success(courseSelectionMapper.insert(selection) > 0);
    }
    
    @ApiOperation("退选课程")
    @PostMapping("/course/drop/{id}")
    public Result<Boolean> dropCourse(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) return Result.unauthorized();
        CourseSelection selection = courseSelectionMapper.selectById(id);
        if (selection == null) {
            return Result.error("选课记录不存在");
        }
        if (!selection.getStudentId().equals(userId)) {
            return Result.error("无权操作");
        }
        selection.setStatus(2);
        return Result.success(courseSelectionMapper.updateById(selection) > 0);
    }
    
    @ApiOperation("获取我的选课列表")
    @GetMapping("/course/my-selections")
    public Result<List<CourseSelection>> mySelections(
            @RequestParam(required = false) String semester) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) return Result.unauthorized();
        LambdaQueryWrapper<CourseSelection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSelection::getStudentId, userId);
        wrapper.eq(CourseSelection::getStatus, 1);
        wrapper.eq(StringUtils.isNotBlank(semester), CourseSelection::getSemester, semester);
        wrapper.orderByDesc(CourseSelection::getCreateTime);
        
        List<CourseSelection> selections = courseSelectionMapper.selectList(wrapper);
        if (!selections.isEmpty()) {
            Set<Long> courseIds = selections.stream().map(CourseSelection::getCourseId).collect(Collectors.toSet());
            Map<Long, Course> courseMap = courseMapper.selectBatchIds(courseIds).stream()
                    .collect(Collectors.toMap(Course::getId, c -> c));
            for (CourseSelection s : selections) {
                Course c = courseMap.get(s.getCourseId());
                if (c != null) {
                    s.setCourseName(c.getCourseName());
                }
            }
        }
        return Result.success(selections);
    }
    
    // ========== 考勤管理 ==========
    
    @ApiOperation("分页查询考勤")
    @GetMapping("/attendance/page")
    public Result<PageResult<Attendance>> pageAttendance(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Attendance query) {
        Long userId = SecurityUtils.getUserId();
        SysUser currentUser = userId != null ? userMapper.selectById(userId) : null;
        
        Page<Attendance> page = new Page<>(current, size);
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        
        // 教师只能看到自己教的课程的考勤
        if (currentUser != null && currentUser.getUserType() != null && currentUser.getUserType() == 6) {
            LambdaQueryWrapper<CourseSchedule> scheduleWrapper = new LambdaQueryWrapper<>();
            scheduleWrapper.eq(CourseSchedule::getTeacherId, userId);
            List<CourseSchedule> schedules = scheduleMapper.selectList(scheduleWrapper);
            
            if (schedules.isEmpty()) {
                return Result.success(new PageResult<>(0L, 0L, current, size, Collections.emptyList()));
            }
            
            Set<Long> courseIds = schedules.stream().map(CourseSchedule::getCourseId).collect(Collectors.toSet());
            wrapper.in(Attendance::getCourseId, courseIds);
        }
        
        if (query != null) {
            wrapper.eq(query.getStudentId() != null, Attendance::getStudentId, query.getStudentId());
            wrapper.eq(query.getCourseId() != null, Attendance::getCourseId, query.getCourseId());
            wrapper.eq(query.getStatus() != null, Attendance::getStatus, query.getStatus());
            wrapper.eq(query.getAttendanceDate() != null, Attendance::getAttendanceDate, query.getAttendanceDate());
        }
        wrapper.orderByDesc(Attendance::getAttendanceDate);
        
        Page<Attendance> result = attendanceMapper.selectPage(page, wrapper);
        
        // 填充学生信息、课程信息、记录人信息
        List<Attendance> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            Set<Long> studentIds = records.stream().map(Attendance::getStudentId).filter(id -> id != null).collect(Collectors.toSet());
            Set<Long> courseIds = records.stream().map(Attendance::getCourseId).filter(id -> id != null).collect(Collectors.toSet());
            Set<Long> recorderIds = records.stream().map(Attendance::getRecorderId).filter(id -> id != null).collect(Collectors.toSet());
            
            Map<Long, SysUser> studentMap = studentIds.isEmpty() ? Collections.emptyMap() :
                    userMapper.selectBatchIds(studentIds).stream().collect(Collectors.toMap(SysUser::getId, u -> u));
            Map<Long, String> courseMap = courseIds.isEmpty() ? Collections.emptyMap() :
                    courseMapper.selectBatchIds(courseIds).stream().collect(Collectors.toMap(Course::getId, Course::getCourseName));
            Map<Long, String> recorderMap = recorderIds.isEmpty() ? Collections.emptyMap() :
                    userMapper.selectBatchIds(recorderIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
            
            // 获取班级信息
            Set<Long> classIds = studentMap.values().stream().map(SysUser::getClassId).filter(id -> id != null).collect(Collectors.toSet());
            Map<Long, String> classMap = classIds.isEmpty() ? Collections.emptyMap() :
                    classMapper.selectBatchIds(classIds).stream().collect(Collectors.toMap(OrgClass::getId, OrgClass::getClassName));
            
            for (Attendance attendance : records) {
                if (attendance.getStudentId() != null) {
                    SysUser student = studentMap.get(attendance.getStudentId());
                    if (student != null) {
                        attendance.setStudentNo(student.getUsername());
                        attendance.setStudentName(student.getRealName());
                        if (student.getClassId() != null) {
                            attendance.setClassName(classMap.get(student.getClassId()));
                        }
                    }
                }
                if (attendance.getCourseId() != null) {
                    attendance.setCourseName(courseMap.get(attendance.getCourseId()));
                }
                if (attendance.getRecorderId() != null) {
                    attendance.setRecorderName(recorderMap.get(attendance.getRecorderId()));
                }
            }
        }
        
        PageResult<Attendance> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("按课程统计考勤（签到率/旷到率）")
    @GetMapping("/attendance/stats")
    public Result<Map<String, Object>> attendanceStats(
            @RequestParam Long courseId,
            @RequestParam(required = false) Long classId) {
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getCourseId, courseId);
        
        if (classId != null) {
            LambdaQueryWrapper<SysUser> studentWrapper = new LambdaQueryWrapper<>();
            studentWrapper.eq(SysUser::getClassId, classId);
            studentWrapper.eq(SysUser::getUserType, 1);
            studentWrapper.eq(SysUser::getDeleted, 0);
            List<SysUser> students = userMapper.selectList(studentWrapper);
            if (students.isEmpty()) {
                Map<String, Object> empty = new java.util.HashMap<>();
                empty.put("total", 0);
                empty.put("attendanceRate", 100.0);
                empty.put("absentRate", 0.0);
                return Result.success(empty);
            }
            Set<Long> studentIds = students.stream().map(SysUser::getId).collect(Collectors.toSet());
            wrapper.in(Attendance::getStudentId, studentIds);
        }
        
        List<Attendance> records = attendanceMapper.selectList(wrapper);
        long total = records.size();
        long normalCount = records.stream().filter(a -> a.getStatus() != null && a.getStatus() == 1).count();
        long absentCount = records.stream().filter(a -> a.getStatus() != null && a.getStatus() == 5).count();
        long lateCount = records.stream().filter(a -> a.getStatus() != null && a.getStatus() == 2).count();
        
        double attendanceRate = total > 0 ? (double) normalCount / total * 100 : 100;
        double absentRate = total > 0 ? (double) absentCount / total * 100 : 0;
        
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", total);
        stats.put("normalCount", normalCount);
        stats.put("lateCount", lateCount);
        stats.put("absentCount", absentCount);
        stats.put("attendanceRate", Math.round(attendanceRate * 10) / 10.0);
        stats.put("absentRate", Math.round(absentRate * 10) / 10.0);
        
        // 按学生分组统计
        Map<Long, List<Attendance>> byStudent = records.stream().collect(Collectors.groupingBy(Attendance::getStudentId));
        List<Map<String, Object>> studentStats = new java.util.ArrayList<>();
        
        Set<Long> allStudentIds = byStudent.keySet();
        Map<Long, SysUser> studentMap = allStudentIds.isEmpty() ? Collections.emptyMap() :
                userMapper.selectBatchIds(allStudentIds).stream().collect(Collectors.toMap(SysUser::getId, u -> u));
        
        for (Map.Entry<Long, List<Attendance>> entry : byStudent.entrySet()) {
            List<Attendance> sa = entry.getValue();
            long sTotal = sa.size();
            long sNormal = sa.stream().filter(a -> a.getStatus() == 1).count();
            long sAbsent = sa.stream().filter(a -> a.getStatus() == 5).count();
            
            Map<String, Object> sMap = new java.util.HashMap<>();
            sMap.put("studentId", entry.getKey());
            SysUser stu = studentMap.get(entry.getKey());
            sMap.put("studentName", stu != null ? stu.getRealName() : "");
            sMap.put("studentNo", stu != null ? stu.getUsername() : "");
            sMap.put("total", sTotal);
            sMap.put("normalCount", sNormal);
            sMap.put("absentCount", sAbsent);
            sMap.put("attendanceRate", sTotal > 0 ? Math.round((double) sNormal / sTotal * 1000) / 10.0 : 100);
            sMap.put("absentRate", sTotal > 0 ? Math.round((double) sAbsent / sTotal * 1000) / 10.0 : 0);
            studentStats.add(sMap);
        }
        stats.put("studentStats", studentStats);
        
        return Result.success(stats);
    }
    
    @ApiOperation("录入考勤")
    @PostMapping("/attendance")
    public Result<Boolean> addAttendance(@RequestBody Attendance attendance) {
        return Result.success(attendanceMapper.insert(attendance) > 0);
    }
    
    @ApiOperation("修改考勤")
    @PutMapping("/attendance")
    public Result<Boolean> updateAttendance(@RequestBody Attendance attendance) {
        return Result.success(attendanceMapper.updateById(attendance) > 0);
    }
    
    @ApiOperation("删除考勤")
    @DeleteMapping("/attendance/{id}")
    public Result<Boolean> deleteAttendance(@PathVariable Long id) {
        return Result.success(attendanceMapper.deleteById(id) > 0);
    }
}
