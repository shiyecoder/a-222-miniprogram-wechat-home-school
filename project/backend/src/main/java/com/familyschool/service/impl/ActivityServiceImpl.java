package com.familyschool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.familyschool.entity.Activity;
import com.familyschool.entity.ActivitySignup;
import com.familyschool.entity.CreditHours;
import com.familyschool.mapper.ActivityMapper;
import com.familyschool.mapper.ActivitySignupMapper;
import com.familyschool.mapper.CreditHoursMapper;
import com.familyschool.security.SecurityUtils;
import com.familyschool.service.ActivityService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动Service实现
 */
@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {
    
    @Autowired
    private ActivitySignupMapper signupMapper;
    
    @Autowired
    private CreditHoursMapper creditHoursMapper;
    
    @Override
    public Page<Activity> pageActivities(Page<Activity> page, Activity query) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getTitle()), Activity::getTitle, query.getTitle());
            wrapper.eq(query.getActivityType() != null, Activity::getActivityType, query.getActivityType());
            wrapper.eq(query.getStatus() != null, Activity::getStatus, query.getStatus());
            wrapper.eq(query.getSchoolId() != null, Activity::getSchoolId, query.getSchoolId());
            wrapper.eq(query.getCollegeId() != null, Activity::getCollegeId, query.getCollegeId());
        }
        wrapper.orderByDesc(Activity::getCreateTime);
        return page(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean signup(Long activityId, Long studentId) {
        // 查询活动
        Activity activity = getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        
        // 检查报名时间
        LocalDateTime now = LocalDateTime.now();
        if (activity.getSignupStart() != null && now.isBefore(activity.getSignupStart())) {
            throw new RuntimeException("报名未开始");
        }
        if (activity.getSignupEnd() != null && now.isAfter(activity.getSignupEnd())) {
            throw new RuntimeException("报名已结束");
        }
        
        // 检查人数限制
        if (activity.getMaxParticipants() > 0 && activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new RuntimeException("报名人数已满");
        }
        
        // 检查是否已报名
        LambdaQueryWrapper<ActivitySignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignup::getActivityId, activityId);
        wrapper.eq(ActivitySignup::getStudentId, studentId);
        wrapper.eq(ActivitySignup::getStatus, 1);
        if (signupMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("您已报名该活动");
        }
        
        // 创建报名记录
        ActivitySignup signup = new ActivitySignup();
        signup.setActivityId(activityId);
        signup.setStudentId(studentId);
        signup.setSignupTime(now);
        signup.setCheckInStatus(0);
        signup.setCreditGranted(0);
        signup.setStatus(1);
        signupMapper.insert(signup);
        
        // 更新报名人数
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        updateById(activity);
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelSignup(Long activityId, Long studentId) {
        // 查询报名记录
        LambdaQueryWrapper<ActivitySignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignup::getActivityId, activityId);
        wrapper.eq(ActivitySignup::getStudentId, studentId);
        wrapper.eq(ActivitySignup::getStatus, 1);
        ActivitySignup signup = signupMapper.selectOne(wrapper);
        
        if (signup == null) {
            throw new RuntimeException("未找到报名记录");
        }
        
        // 更新报名状态
        signup.setStatus(2);
        signupMapper.updateById(signup);
        
        // 更新报名人数
        Activity activity = getById(activityId);
        if (activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            updateById(activity);
        }
        
        return true;
    }
    
    @Override
    public boolean checkIn(Long activityId, Long studentId) {
        // 查询报名记录
        LambdaQueryWrapper<ActivitySignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignup::getActivityId, activityId);
        wrapper.eq(ActivitySignup::getStudentId, studentId);
        wrapper.eq(ActivitySignup::getStatus, 1);
        ActivitySignup signup = signupMapper.selectOne(wrapper);
        
        if (signup == null) {
            throw new RuntimeException("未找到报名记录");
        }
        
        if (signup.getCheckInStatus() == 1) {
            throw new RuntimeException("您已签到");
        }
        
        // 更新签到状态
        signup.setCheckInStatus(1);
        signup.setCheckInTime(LocalDateTime.now());
        return signupMapper.updateById(signup) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean grantCreditHours(Long activityId) {
        // 查询活动
        Activity activity = getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        
        if (activity.getCreditHours() == null || activity.getCreditHours().doubleValue() <= 0) {
            throw new RuntimeException("该活动未设置学时");
        }
        
        // 查询已签到且未发放学时的报名记录
        LambdaQueryWrapper<ActivitySignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignup::getActivityId, activityId);
        wrapper.eq(ActivitySignup::getCheckInStatus, 1);
        wrapper.eq(ActivitySignup::getCreditGranted, 0);
        wrapper.eq(ActivitySignup::getStatus, 1);
        List<ActivitySignup> signups = signupMapper.selectList(wrapper);
        
        Long operatorId = SecurityUtils.getUserId();
        
        for (ActivitySignup signup : signups) {
            // 创建学时记录
            CreditHours creditHours = new CreditHours();
            creditHours.setStudentId(signup.getStudentId());
            creditHours.setSourceType(activity.getActivityType()); // 1-校级活动 2-院级活动
            creditHours.setSourceId(activityId);
            creditHours.setSourceName(activity.getTitle());
            creditHours.setCreditHours(activity.getCreditHours());
            creditHours.setGrantTime(LocalDateTime.now());
            creditHours.setOperatorId(operatorId);
            creditHoursMapper.insert(creditHours);
            
            // 更新报名记录
            signup.setCreditGranted(1);
            signupMapper.updateById(signup);
        }
        
        return true;
    }
    
    @Override
    public Page<?> myActivities(Page<?> page, Long studentId, Integer checkInStatus) {
        // 简化实现：直接查询报名记录并关联活动信息
        LambdaQueryWrapper<ActivitySignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignup::getStudentId, studentId);
        wrapper.eq(ActivitySignup::getStatus, 1); // 有效报名
        if (checkInStatus != null) {
            wrapper.eq(ActivitySignup::getCheckInStatus, checkInStatus);
        }
        wrapper.orderByDesc(ActivitySignup::getSignupTime);
        
        Page<ActivitySignup> signupPage = new Page<>(page.getCurrent(), page.getSize());
        Page<ActivitySignup> result = signupMapper.selectPage(signupPage, wrapper);
        
        // 填充活动信息
        for (ActivitySignup signup : result.getRecords()) {
            Activity activity = getById(signup.getActivityId());
            if (activity != null) {
                // 使用Map存储额外信息，这里简化处理
                signup.setActivityName(activity.getTitle());
                signup.setCoverImage(activity.getCoverImage());
                signup.setLocation(activity.getLocation());
                signup.setActivityTime(activity.getStartTime());
                signup.setActivityCreditHours(activity.getCreditHours());
                signup.setActivityType(activity.getActivityType());
            }
        }
        
        return result;
    }
    
    @Override
    public boolean signInBySignupId(Long signupId, Long userId) {
        ActivitySignup signup = signupMapper.selectById(signupId);
        if (signup == null) {
            throw new RuntimeException("报名记录不存在");
        }
        if (userId != null && !userId.equals(signup.getStudentId())) {
            throw new RuntimeException("无权操作该报名记录");
        }
        if (signup.getCheckInStatus() == 1) {
            throw new RuntimeException("您已签到");
        }
        
        signup.setCheckInStatus(1);
        signup.setCheckInTime(LocalDateTime.now());
        return signupMapper.updateById(signup) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelSignupById(Long signupId, Long userId) {
        ActivitySignup signup = signupMapper.selectById(signupId);
        if (signup == null) {
            throw new RuntimeException("报名记录不存在");
        }
        if (userId != null && !userId.equals(signup.getStudentId())) {
            throw new RuntimeException("无权操作该报名记录");
        }
        
        signup.setStatus(2);
        signupMapper.updateById(signup);
        
        Activity activity = getById(signup.getActivityId());
        if (activity != null && activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            updateById(activity);
        }
        
        return true;
    }
}


