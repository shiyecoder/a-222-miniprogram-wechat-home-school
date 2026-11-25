package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.LevelExam;
import com.familyschool.entity.LevelExamSignup;
import com.familyschool.entity.OrgClass;
import com.familyschool.entity.OrgCollege;
import com.familyschool.entity.SysUser;
import com.familyschool.mapper.LevelExamMapper;
import com.familyschool.mapper.LevelExamSignupMapper;
import com.familyschool.mapper.OrgClassMapper;
import com.familyschool.mapper.OrgCollegeMapper;
import com.familyschool.mapper.SysUserMapper;
import com.familyschool.security.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 等级考试Controller
 */
@Api(tags = "等级考试管理")
@RestController
@RequestMapping("/exam")
public class ExamController {
    
    @Autowired
    private LevelExamMapper examMapper;
    
    @Autowired
    private LevelExamSignupMapper signupMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private OrgCollegeMapper collegeMapper;
    
    @Autowired
    private OrgClassMapper classMapper;
    
    // ========== 等级考试管理 ==========
    
    @ApiOperation("分页查询等级考试")
    @GetMapping("/level/page")
    public Result<PageResult<LevelExam>> pageLevelExam(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            LevelExam query) {
        Page<LevelExam> page = new Page<>(current, size);
        LambdaQueryWrapper<LevelExam> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getExamName()), LevelExam::getExamName, query.getExamName());
            wrapper.eq(query.getStatus() != null, LevelExam::getStatus, query.getStatus());
            wrapper.eq(StringUtils.isNotBlank(query.getExamType()), LevelExam::getExamType, query.getExamType());
        }
        wrapper.eq(LevelExam::getDeleted, 0);
        wrapper.orderByDesc(LevelExam::getCreateTime);
        
        Page<LevelExam> result = examMapper.selectPage(page, wrapper);
        PageResult<LevelExam> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取等级考试列表")
    @GetMapping("/level/list")
    public Result<List<LevelExam>> listLevelExam() {
        LambdaQueryWrapper<LevelExam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LevelExam::getDeleted, 0);
        wrapper.orderByDesc(LevelExam::getCreateTime);
        return Result.success(examMapper.selectList(wrapper));
    }
    
    @ApiOperation("新增等级考试")
    @PostMapping("/level")
    public Result<Boolean> addLevelExam(@RequestBody LevelExam exam) {
        exam.setDeleted(0);
        exam.setCreateTime(LocalDateTime.now());
        return Result.success(examMapper.insert(exam) > 0);
    }
    
    @ApiOperation("修改等级考试")
    @PutMapping("/level")
    public Result<Boolean> updateLevelExam(@RequestBody LevelExam exam) {
        exam.setUpdateTime(LocalDateTime.now());
        return Result.success(examMapper.updateById(exam) > 0);
    }
    
    @ApiOperation("删除等级考试")
    @DeleteMapping("/level/{id}")
    public Result<Boolean> deleteLevelExam(@PathVariable Long id) {
        LevelExam exam = new LevelExam();
        exam.setId(id);
        exam.setDeleted(1);
        return Result.success(examMapper.updateById(exam) > 0);
    }
    
    // ========== 考试报名管理 ==========
    
    @ApiOperation("分页查询考试报名")
    @GetMapping("/signup/page")
    public Result<PageResult<LevelExamSignup>> pageSignup(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            LevelExamSignup query) {
        Page<LevelExamSignup> page = new Page<>(current, size);
        LambdaQueryWrapper<LevelExamSignup> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.eq(query.getExamId() != null, LevelExamSignup::getExamId, query.getExamId());
            wrapper.eq(query.getStudentId() != null, LevelExamSignup::getStudentId, query.getStudentId());
            wrapper.eq(query.getPayStatus() != null, LevelExamSignup::getPayStatus, query.getPayStatus());
            wrapper.eq(query.getStatus() != null, LevelExamSignup::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(LevelExamSignup::getSignupTime);
        
        Page<LevelExamSignup> result = signupMapper.selectPage(page, wrapper);
        
        // 填充关联信息
        List<LevelExamSignup> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            // 收集ID
            Set<Long> examIds = new HashSet<>();
            Set<Long> studentIds = new HashSet<>();
            for (LevelExamSignup signup : records) {
                if (signup.getExamId() != null) examIds.add(signup.getExamId());
                if (signup.getStudentId() != null) studentIds.add(signup.getStudentId());
            }
            
            // 查询考试信息
            Map<Long, String> examMap = examIds.isEmpty() ? Collections.emptyMap() :
                    examMapper.selectBatchIds(examIds).stream()
                            .collect(Collectors.toMap(LevelExam::getId, LevelExam::getExamName));
            
            // 查询学生信息
            Map<Long, SysUser> studentMap = studentIds.isEmpty() ? Collections.emptyMap() :
                    userMapper.selectBatchIds(studentIds).stream()
                            .collect(Collectors.toMap(SysUser::getId, u -> u));
            
            // 收集学院和班级ID
            Set<Long> collegeIds = new HashSet<>();
            Set<Long> classIds = new HashSet<>();
            for (SysUser student : studentMap.values()) {
                if (student.getCollegeId() != null) collegeIds.add(student.getCollegeId());
                if (student.getClassId() != null) classIds.add(student.getClassId());
            }
            
            // 查询学院和班级
            Map<Long, String> collegeMap = collegeIds.isEmpty() ? Collections.emptyMap() :
                    collegeMapper.selectBatchIds(collegeIds).stream()
                            .collect(Collectors.toMap(OrgCollege::getId, OrgCollege::getCollegeName));
            Map<Long, String> classMap = classIds.isEmpty() ? Collections.emptyMap() :
                    classMapper.selectBatchIds(classIds).stream()
                            .collect(Collectors.toMap(OrgClass::getId, OrgClass::getClassName));
            
            // 填充数据
            for (LevelExamSignup signup : records) {
                if (signup.getExamId() != null) {
                    signup.setExamName(examMap.get(signup.getExamId()));
                }
                if (signup.getStudentId() != null) {
                    SysUser student = studentMap.get(signup.getStudentId());
                    if (student != null) {
                        signup.setStudentNo(student.getUsername());
                        signup.setStudentName(student.getRealName());
                        if (student.getCollegeId() != null) {
                            signup.setCollegeName(collegeMap.get(student.getCollegeId()));
                        }
                        if (student.getClassId() != null) {
                            signup.setClassName(classMap.get(student.getClassId()));
                        }
                    }
                }
            }
        }
        
        PageResult<LevelExamSignup> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("考试报名")
    @PostMapping("/signup")
    public Result<Boolean> signup(@RequestBody LevelExamSignup signup) {
        Long studentId = SecurityUtils.getUserId();
        if (studentId == null) {
            return Result.unauthorized();
        }
        
        // 检查是否已报名
        LambdaQueryWrapper<LevelExamSignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LevelExamSignup::getExamId, signup.getExamId());
        wrapper.eq(LevelExamSignup::getStudentId, studentId);
        wrapper.ne(LevelExamSignup::getStatus, 2); // 排除已取消的
        if (signupMapper.selectCount(wrapper) > 0) {
            return Result.error("您已报名该考试");
        }
        
        signup.setStudentId(studentId);
        signup.setSignupTime(LocalDateTime.now());
        signup.setPayStatus(0); // 待支付
        signup.setStatus(1); // 有效
        return Result.success(signupMapper.insert(signup) > 0);
    }

    @ApiOperation("确认支付")
    @PostMapping("/signup/{id}/confirmPay")
    public Result<Boolean> confirmPay(@PathVariable Long id) {
        LevelExamSignup existing = signupMapper.selectById(id);
        if (existing == null) return Result.error("报名记录不存在");
        Long userId = SecurityUtils.getUserId();
        if (userId != null && !userId.equals(existing.getStudentId())) {
            return Result.error("无权操作");
        }
        LevelExamSignup signup = new LevelExamSignup();
        signup.setId(id);
        signup.setPayStatus(1);
        return Result.success(signupMapper.updateById(signup) > 0);
    }
    
    @ApiOperation("取消报名")
    @PostMapping("/signup/{id}/cancel")
    public Result<Boolean> cancelSignup(@PathVariable Long id) {
        LevelExamSignup existing = signupMapper.selectById(id);
        if (existing == null) return Result.error("报名记录不存在");
        Long userId = SecurityUtils.getUserId();
        if (userId != null && !userId.equals(existing.getStudentId())) {
            return Result.error("无权操作");
        }
        LevelExamSignup signup = new LevelExamSignup();
        signup.setId(id);
        signup.setStatus(2);
        return Result.success(signupMapper.updateById(signup) > 0);
    }
}
