package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.OrgClass;
import com.familyschool.entity.OrgCollege;
import com.familyschool.entity.OrgMajor;
import com.familyschool.entity.OrgSchool;
import com.familyschool.mapper.OrgClassMapper;
import com.familyschool.mapper.OrgCollegeMapper;
import com.familyschool.mapper.OrgMajorMapper;
import com.familyschool.mapper.OrgSchoolMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 组织架构Controller
 */
@Api(tags = "组织架构管理")
@RestController
@RequestMapping("/org")
public class OrgController {
    
    @Autowired
    private OrgSchoolMapper schoolMapper;
    
    @Autowired
    private OrgCollegeMapper collegeMapper;
    
    @Autowired
    private OrgMajorMapper majorMapper;
    
    @Autowired
    private OrgClassMapper classMapper;
    
    // ========== 学校管理 ==========
    
    @ApiOperation("分页查询学校")
    @GetMapping("/school/page")
    public Result<PageResult<OrgSchool>> pageSchool(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            OrgSchool query) {
        Page<OrgSchool> page = new Page<>(current, size);
        LambdaQueryWrapper<OrgSchool> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getSchoolName()), OrgSchool::getSchoolName, query.getSchoolName());
        }
        Page<OrgSchool> result = schoolMapper.selectPage(page, wrapper);
        PageResult<OrgSchool> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取所有学校")
    @GetMapping("/school/list")
    public Result<List<OrgSchool>> listSchool() {
        return Result.success(schoolMapper.selectList(null));
    }
    
    @ApiOperation("新增学校")
    @PostMapping("/school")
    public Result<Boolean> addSchool(@RequestBody OrgSchool school) {
        return Result.success(schoolMapper.insert(school) > 0);
    }
    
    @ApiOperation("修改学校")
    @PutMapping("/school")
    public Result<Boolean> updateSchool(@RequestBody OrgSchool school) {
        return Result.success(schoolMapper.updateById(school) > 0);
    }
    
    @ApiOperation("删除学校")
    @DeleteMapping("/school/{id}")
    public Result<Boolean> deleteSchool(@PathVariable Long id) {
        return Result.success(schoolMapper.deleteById(id) > 0);
    }
    
    // ========== 学院管理 ==========
    
    @ApiOperation("分页查询学院")
    @GetMapping("/college/page")
    public Result<PageResult<OrgCollege>> pageCollege(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            OrgCollege query) {
        Page<OrgCollege> page = new Page<>(current, size);
        LambdaQueryWrapper<OrgCollege> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getCollegeName()), OrgCollege::getCollegeName, query.getCollegeName());
            wrapper.eq(query.getSchoolId() != null, OrgCollege::getSchoolId, query.getSchoolId());
        }
        Page<OrgCollege> result = collegeMapper.selectPage(page, wrapper);
        PageResult<OrgCollege> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("根据学校ID获取学院列表")
    @GetMapping("/college/list")
    public Result<List<OrgCollege>> listCollege(@RequestParam(required = false) Long schoolId) {
        LambdaQueryWrapper<OrgCollege> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(schoolId != null, OrgCollege::getSchoolId, schoolId);
        return Result.success(collegeMapper.selectList(wrapper));
    }
    
    @ApiOperation("新增学院")
    @PostMapping("/college")
    public Result<Boolean> addCollege(@RequestBody OrgCollege college) {
        return Result.success(collegeMapper.insert(college) > 0);
    }
    
    @ApiOperation("修改学院")
    @PutMapping("/college")
    public Result<Boolean> updateCollege(@RequestBody OrgCollege college) {
        return Result.success(collegeMapper.updateById(college) > 0);
    }
    
    @ApiOperation("删除学院")
    @DeleteMapping("/college/{id}")
    public Result<Boolean> deleteCollege(@PathVariable Long id) {
        return Result.success(collegeMapper.deleteById(id) > 0);
    }
    
    // ========== 专业管理 ==========
    
    @ApiOperation("分页查询专业")
    @GetMapping("/major/page")
    public Result<PageResult<OrgMajor>> pageMajor(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            OrgMajor query) {
        Page<OrgMajor> page = new Page<>(current, size);
        LambdaQueryWrapper<OrgMajor> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getMajorName()), OrgMajor::getMajorName, query.getMajorName());
            wrapper.eq(query.getCollegeId() != null, OrgMajor::getCollegeId, query.getCollegeId());
        }
        Page<OrgMajor> result = majorMapper.selectPage(page, wrapper);
        PageResult<OrgMajor> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("根据学院ID获取专业列表")
    @GetMapping("/major/list")
    public Result<List<OrgMajor>> listMajor(@RequestParam(required = false) Long collegeId) {
        LambdaQueryWrapper<OrgMajor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(collegeId != null, OrgMajor::getCollegeId, collegeId);
        return Result.success(majorMapper.selectList(wrapper));
    }
    
    @ApiOperation("新增专业")
    @PostMapping("/major")
    public Result<Boolean> addMajor(@RequestBody OrgMajor major) {
        return Result.success(majorMapper.insert(major) > 0);
    }
    
    @ApiOperation("修改专业")
    @PutMapping("/major")
    public Result<Boolean> updateMajor(@RequestBody OrgMajor major) {
        return Result.success(majorMapper.updateById(major) > 0);
    }
    
    @ApiOperation("删除专业")
    @DeleteMapping("/major/{id}")
    public Result<Boolean> deleteMajor(@PathVariable Long id) {
        return Result.success(majorMapper.deleteById(id) > 0);
    }
    
    // ========== 班级管理 ==========
    
    @ApiOperation("分页查询班级")
    @GetMapping("/class/page")
    public Result<PageResult<OrgClass>> pageClass(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            OrgClass query) {
        Page<OrgClass> page = new Page<>(current, size);
        LambdaQueryWrapper<OrgClass> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getClassName()), OrgClass::getClassName, query.getClassName());
            wrapper.eq(query.getMajorId() != null, OrgClass::getMajorId, query.getMajorId());
            wrapper.eq(query.getCollegeId() != null, OrgClass::getCollegeId, query.getCollegeId());
        }
        Page<OrgClass> result = classMapper.selectPage(page, wrapper);
        PageResult<OrgClass> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("根据专业ID获取班级列表")
    @GetMapping("/class/list")
    public Result<List<OrgClass>> listClass(@RequestParam(required = false) Long majorId) {
        LambdaQueryWrapper<OrgClass> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(majorId != null, OrgClass::getMajorId, majorId);
        return Result.success(classMapper.selectList(wrapper));
    }
    
    @ApiOperation("根据学院ID获取班级列表")
    @GetMapping("/class/listByCollege")
    public Result<List<OrgClass>> listClassByCollege(@RequestParam(required = false) Long collegeId) {
        LambdaQueryWrapper<OrgClass> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(collegeId != null, OrgClass::getCollegeId, collegeId);
        return Result.success(classMapper.selectList(wrapper));
    }
    
    @ApiOperation("新增班级")
    @PostMapping("/class")
    public Result<Boolean> addClass(@RequestBody OrgClass orgClass) {
        return Result.success(classMapper.insert(orgClass) > 0);
    }
    
    @ApiOperation("修改班级")
    @PutMapping("/class")
    public Result<Boolean> updateClass(@RequestBody OrgClass orgClass) {
        return Result.success(classMapper.updateById(orgClass) > 0);
    }
    
    @ApiOperation("删除班级")
    @DeleteMapping("/class/{id}")
    public Result<Boolean> deleteClass(@PathVariable Long id) {
        return Result.success(classMapper.deleteById(id) > 0);
    }
}









