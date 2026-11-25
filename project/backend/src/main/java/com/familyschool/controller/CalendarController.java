package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.SchoolCalendar;
import com.familyschool.mapper.SchoolCalendarMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 校历Controller
 */
@Api(tags = "校历管理")
@RestController
@RequestMapping("/calendar")
public class CalendarController {
    
    @Autowired
    private SchoolCalendarMapper calendarMapper;
    
    @ApiOperation("分页查询校历")
    @GetMapping("/page")
    public Result<PageResult<SchoolCalendar>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            SchoolCalendar query) {
        Page<SchoolCalendar> page = new Page<>(current, size);
        LambdaQueryWrapper<SchoolCalendar> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.eq(StringUtils.isNotBlank(query.getSemester()), SchoolCalendar::getSemester, query.getSemester());
            wrapper.eq(query.getEventType() != null, SchoolCalendar::getEventType, query.getEventType());
            wrapper.eq(query.getSchoolId() != null, SchoolCalendar::getSchoolId, query.getSchoolId());
        }
        wrapper.orderByAsc(SchoolCalendar::getEventDate);
        
        Page<SchoolCalendar> result = calendarMapper.selectPage(page, wrapper);
        PageResult<SchoolCalendar> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取校历列表")
    @GetMapping("/list")
    public Result<List<SchoolCalendar>> list(
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) Long schoolId) {
        LambdaQueryWrapper<SchoolCalendar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(semester), SchoolCalendar::getSemester, semester);
        wrapper.eq(schoolId != null, SchoolCalendar::getSchoolId, schoolId);
        wrapper.orderByAsc(SchoolCalendar::getEventDate);
        return Result.success(calendarMapper.selectList(wrapper));
    }
    
    @ApiOperation("新增校历事件")
    @PostMapping
    public Result<Boolean> add(@RequestBody SchoolCalendar calendar) {
        calendar.setCreateTime(LocalDateTime.now());
        return Result.success(calendarMapper.insert(calendar) > 0);
    }
    
    @ApiOperation("修改校历事件")
    @PutMapping
    public Result<Boolean> update(@RequestBody SchoolCalendar calendar) {
        return Result.success(calendarMapper.updateById(calendar) > 0);
    }
    
    @ApiOperation("删除校历事件")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(calendarMapper.deleteById(id) > 0);
    }
}
