package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.Community;
import com.familyschool.entity.VolunteerActivity;
import com.familyschool.entity.VolunteerSignup;
import com.familyschool.mapper.CommunityMapper;
import com.familyschool.mapper.VolunteerActivityMapper;
import com.familyschool.mapper.VolunteerSignupMapper;
import com.familyschool.security.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 志愿活动Controller
 */
@Api(tags = "志愿活动管理")
@RestController
@RequestMapping("/volunteer")
public class VolunteerController {
    
    @Autowired
    private VolunteerActivityMapper volunteerMapper;
    
    @Autowired
    private CommunityMapper communityMapper;
    
    @Autowired
    private VolunteerSignupMapper volunteerSignupMapper;
    
    @ApiOperation("分页查询志愿活动")
    @GetMapping("/page")
    public Result<PageResult<VolunteerActivity>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            VolunteerActivity query) {
        Page<VolunteerActivity> page = new Page<>(current, size);
        LambdaQueryWrapper<VolunteerActivity> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getTitle()), VolunteerActivity::getTitle, query.getTitle());
            wrapper.eq(query.getStatus() != null, VolunteerActivity::getStatus, query.getStatus());
            wrapper.eq(query.getCommunityId() != null, VolunteerActivity::getCommunityId, query.getCommunityId());
        }
        wrapper.eq(VolunteerActivity::getDeleted, 0);
        wrapper.orderByDesc(VolunteerActivity::getCreateTime);
        
        Page<VolunteerActivity> result = volunteerMapper.selectPage(page, wrapper);
        
        // 填充社区名称
        List<VolunteerActivity> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            Set<Long> communityIds = records.stream()
                    .map(VolunteerActivity::getCommunityId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());
            Map<Long, String> communityMap = communityIds.isEmpty() ? Collections.emptyMap() :
                    communityMapper.selectBatchIds(communityIds).stream()
                            .collect(Collectors.toMap(Community::getId, Community::getCommunityName));
            for (VolunteerActivity activity : records) {
                if (activity.getCommunityId() != null) {
                    activity.setCommunityName(communityMap.get(activity.getCommunityId()));
                }
            }
        }
        
        PageResult<VolunteerActivity> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取志愿活动列表")
    @GetMapping("/list")
    public Result<List<VolunteerActivity>> list(@RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<VolunteerActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, VolunteerActivity::getStatus, status);
        wrapper.eq(VolunteerActivity::getDeleted, 0);
        wrapper.orderByDesc(VolunteerActivity::getCreateTime);
        return Result.success(volunteerMapper.selectList(wrapper));
    }
    
    @ApiOperation("新增志愿活动")
    @PostMapping
    public Result<Boolean> add(@RequestBody VolunteerActivity activity) {
        activity.setCurrentParticipants(0);
        activity.setDeleted(0);
        activity.setCreateTime(LocalDateTime.now());
        return Result.success(volunteerMapper.insert(activity) > 0);
    }
    
    @ApiOperation("修改志愿活动")
    @PutMapping
    public Result<Boolean> update(@RequestBody VolunteerActivity activity) {
        activity.setUpdateTime(LocalDateTime.now());
        return Result.success(volunteerMapper.updateById(activity) > 0);
    }
    
    @ApiOperation("删除志愿活动")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        VolunteerActivity activity = new VolunteerActivity();
        activity.setId(id);
        activity.setDeleted(1);
        return Result.success(volunteerMapper.updateById(activity) > 0);
    }
    
    @ApiOperation("报名志愿活动")
    @PostMapping("/{id}/signup")
    public Result<Boolean> signup(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) return Result.unauthorized();
        
        VolunteerActivity activity = volunteerMapper.selectById(id);
        if (activity == null || activity.getDeleted() == 1) {
            return Result.error("活动不存在");
        }
        
        LambdaQueryWrapper<VolunteerSignup> check = new LambdaQueryWrapper<>();
        check.eq(VolunteerSignup::getActivityId, id);
        check.eq(VolunteerSignup::getStudentId, userId);
        check.eq(VolunteerSignup::getStatus, 1);
        if (volunteerSignupMapper.selectCount(check) > 0) {
            return Result.error("您已报名该活动");
        }
        
        if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0
                && activity.getCurrentParticipants() != null
                && activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            return Result.error("报名人数已满");
        }
        
        VolunteerSignup signup = new VolunteerSignup();
        signup.setActivityId(id);
        signup.setStudentId(userId);
        signup.setSignupTime(LocalDateTime.now());
        signup.setCheckStatus(0);
        signup.setCreditGranted(0);
        signup.setStatus(1);
        signup.setCreateTime(LocalDateTime.now());
        volunteerSignupMapper.insert(signup);
        
        activity.setCurrentParticipants((activity.getCurrentParticipants() != null ? activity.getCurrentParticipants() : 0) + 1);
        volunteerMapper.updateById(activity);
        
        return Result.success(true);
    }
    
    @ApiOperation("取消报名志愿活动")
    @PostMapping("/{id}/cancelSignup")
    public Result<Boolean> cancelSignup(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) return Result.unauthorized();
        
        LambdaQueryWrapper<VolunteerSignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VolunteerSignup::getActivityId, id);
        wrapper.eq(VolunteerSignup::getStudentId, userId);
        wrapper.eq(VolunteerSignup::getStatus, 1);
        VolunteerSignup signup = volunteerSignupMapper.selectOne(wrapper);
        
        if (signup == null) {
            return Result.error("您未报名该活动");
        }
        
        signup.setStatus(2);
        volunteerSignupMapper.updateById(signup);
        
        VolunteerActivity activity = volunteerMapper.selectById(id);
        if (activity != null && activity.getCurrentParticipants() != null && activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            volunteerMapper.updateById(activity);
        }
        
        return Result.success(true);
    }
}
