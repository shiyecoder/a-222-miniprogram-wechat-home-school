package com.familyschool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.familyschool.entity.Activity;

/**
 * 活动Service接口
 */
public interface ActivityService extends IService<Activity> {
    
    /**
     * 分页查询活动
     */
    Page<Activity> pageActivities(Page<Activity> page, Activity query);
    
    /**
     * 报名活动
     */
    boolean signup(Long activityId, Long studentId);
    
    /**
     * 取消报名
     */
    boolean cancelSignup(Long activityId, Long studentId);
    
    /**
     * 签到
     */
    boolean checkIn(Long activityId, Long studentId);
    
    /**
     * 发放学时
     */
    boolean grantCreditHours(Long activityId);
    
    /**
     * 我的活动
     */
    Page<?> myActivities(Page<?> page, Long studentId, Integer checkInStatus);
    
    /**
     * 通过报名ID签到
     */
    boolean signInBySignupId(Long signupId, Long userId);
    
    /**
     * 通过报名ID取消报名
     */
    boolean cancelSignupById(Long signupId, Long userId);
}


