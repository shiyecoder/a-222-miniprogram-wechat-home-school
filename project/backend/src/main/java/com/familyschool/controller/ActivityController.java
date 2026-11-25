package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.Activity;
import com.familyschool.entity.ActivitySignup;
import com.familyschool.mapper.ActivitySignupMapper;
import com.familyschool.security.SecurityUtils;
import com.familyschool.service.ActivityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 活动管理Controller
 */
@Api(tags = "活动管理")
@RestController
@RequestMapping("/activity")
public class ActivityController {
    
    @Autowired
    private ActivityService activityService;
    
    @Autowired
    private ActivitySignupMapper activitySignupMapper;
    
    @ApiOperation("分页查询活动")
    @GetMapping({"/page", "/list"})
    public Result<PageResult<Activity>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(defaultValue = "10") Long pageSize,
            Activity query) {
        // 兼容 current/size 和 pageNum/pageSize 两种参数
        Long actualCurrent = pageNum != null && pageNum > 1 ? pageNum : current;
        Long actualSize = pageSize != null && pageSize != 10 ? pageSize : size;
        Page<Activity> page = new Page<>(actualCurrent, actualSize);
        Page<Activity> result = activityService.pageActivities(page, query);
        PageResult<Activity> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取活动详情")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        Activity activity = activityService.getById(id);
        if (activity == null) return Result.error("活动不存在");
        Map<String, Object> data = new HashMap<>();
        data.put("id", activity.getId());
        data.put("title", activity.getTitle());
        data.put("activityType", activity.getActivityType());
        data.put("coverImage", activity.getCoverImage());
        data.put("content", activity.getContent());
        data.put("location", activity.getLocation());
        data.put("startTime", activity.getStartTime());
        data.put("endTime", activity.getEndTime());
        data.put("maxParticipants", activity.getMaxParticipants());
        data.put("currentParticipants", activity.getCurrentParticipants());
        data.put("creditHours", activity.getCreditHours());
        data.put("signCode", activity.getSignCode());
        data.put("status", activity.getStatus());
        Long userId = SecurityUtils.getUserId();
        boolean isSignedUp = false;
        if (userId != null) {
            LambdaQueryWrapper<ActivitySignup> w = new LambdaQueryWrapper<>();
            w.eq(ActivitySignup::getActivityId, id);
            w.eq(ActivitySignup::getStudentId, userId);
            w.eq(ActivitySignup::getStatus, 1);
            isSignedUp = activitySignupMapper.selectCount(w) > 0;
        }
        data.put("isSignedUp", isSignedUp);
        return Result.success(data);
    }
    
    @ApiOperation("新增活动")
    @PostMapping
    public Result<Boolean> add(@RequestBody Activity activity) {
        activity.setPublisherId(SecurityUtils.getUserId());
        activity.setCurrentParticipants(0);
        activity.setSignCode("SIGN_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        boolean result = activityService.save(activity);
        return Result.success(result);
    }
    
    @ApiOperation("修改活动")
    @PutMapping
    public Result<Boolean> update(@RequestBody Activity activity) {
        boolean result = activityService.updateById(activity);
        return Result.success(result);
    }
    
    @ApiOperation("删除活动")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = activityService.removeById(id);
        return Result.success(result);
    }
    
    @ApiOperation("报名活动")
    @PostMapping("/{id}/signup")
    public Result<Boolean> signup(@PathVariable Long id) {
        try {
            Long studentId = SecurityUtils.getUserId();
            if (studentId == null) return Result.unauthorized();
            boolean result = activityService.signup(id, studentId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("取消报名")
    @PostMapping("/{id}/cancelSignup")
    public Result<Boolean> cancelSignup(@PathVariable Long id) {
        try {
            Long studentId = SecurityUtils.getUserId();
            if (studentId == null) return Result.unauthorized();
            boolean result = activityService.cancelSignup(id, studentId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("签到")
    @PostMapping("/{id}/checkIn")
    public Result<Boolean> checkIn(@PathVariable Long id) {
        try {
            Long studentId = SecurityUtils.getUserId();
            if (studentId == null) return Result.unauthorized();
            boolean result = activityService.checkIn(id, studentId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("发放学时")
    @PostMapping("/{id}/grantCreditHours")
    public Result<Boolean> grantCreditHours(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getUserId();
            Activity activity = activityService.getById(id);
            if (activity == null) return Result.error("活动不存在");
            if (userId != null && activity.getPublisherId() != null
                    && !userId.equals(activity.getPublisherId())) {
                return Result.error("只有活动发布者才能发放学时");
            }
            boolean result = activityService.grantCreditHours(id);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("我的活动")
    @GetMapping("/my")
    public Result<PageResult<?>> myActivities(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) Integer checkInStatus) {
        try {
            Long studentId = SecurityUtils.getUserId();
            Page<?> page = new Page<>(pageNum, pageSize);
            Page<?> result = activityService.myActivities(page, studentId, checkInStatus);
            PageResult<?> pageResult = new PageResult<>(
                    result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("获取活动签到码")
    @GetMapping("/{id}/signCode")
    public Result<Map<String, Object>> getSignCode(@PathVariable Long id) {
        Activity activity = activityService.getById(id);
        if (activity == null) return Result.error("活动不存在");
        String signCode = activity.getSignCode();
        if (signCode == null || signCode.isEmpty()) {
            signCode = "SIGN_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
            activity.setSignCode(signCode);
            activityService.updateById(activity);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("signCode", signCode);
        data.put("activityId", id);
        data.put("activityTitle", activity.getTitle());
        return Result.success(data);
    }
    
    @ApiOperation("扫码签到")
    @PostMapping("/scanSign")
    public Result<Boolean> scanSign(@RequestBody Map<String, String> params) {
        String signCode = params.get("signCode");
        if (signCode == null || signCode.isEmpty()) {
            return Result.error("签到码不能为空");
        }
        Long userId = SecurityUtils.getUserId();
        if (userId == null) return Result.unauthorized();
        
        LambdaQueryWrapper<Activity> aw = new LambdaQueryWrapper<>();
        aw.eq(Activity::getSignCode, signCode);
        aw.eq(Activity::getDeleted, 0);
        Activity activity = activityService.getOne(aw);
        if (activity == null) {
            return Result.error("无效的签到码");
        }
        if (activity.getStatus() == null || activity.getStatus() < 1) {
            return Result.error("活动尚未开始");
        }
        if (activity.getStatus() > 3) {
            return Result.error("活动已取消");
        }
        
        LambdaQueryWrapper<ActivitySignup> sw = new LambdaQueryWrapper<>();
        sw.eq(ActivitySignup::getActivityId, activity.getId());
        sw.eq(ActivitySignup::getStudentId, userId);
        sw.eq(ActivitySignup::getStatus, 1);
        ActivitySignup signup = activitySignupMapper.selectOne(sw);
        if (signup == null) {
            return Result.error("您未报名该活动，请先报名");
        }
        if (signup.getCheckInStatus() != null && signup.getCheckInStatus() == 1) {
            return Result.error("您已签到，无需重复签到");
        }
        
        signup.setCheckInStatus(1);
        signup.setCheckInTime(java.time.LocalDateTime.now());
        activitySignupMapper.updateById(signup);
        return Result.success(true);
    }
    
    @ApiOperation("活动签到（小程序）")
    @PostMapping("/signup/{signupId}/signin")
    public Result<Boolean> signIn(@PathVariable Long signupId) {
        try {
            Long userId = SecurityUtils.getUserId();
            boolean result = activityService.signInBySignupId(signupId, userId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("取消报名（小程序）")
    @PostMapping("/signup/{signupId}/cancel")
    public Result<Boolean> cancelSignupById(@PathVariable Long signupId) {
        try {
            Long userId = SecurityUtils.getUserId();
            boolean result = activityService.cancelSignupById(signupId, userId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}


